package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.dto.RefreshResult;
import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.auth.internal.application.port.out.AccessTokenIssuer;
import com.zoonza.punchout.auth.internal.domain.*;
import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.api.UserFinder;
import com.zoonza.punchout.user.api.UserInfo;
import com.zoonza.punchout.user.api.UserRegistrar;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {
    private final static Duration SIGNUP_TTL = Duration.ofMinutes(10);
    private final static Duration ROTATION_GRACE_PERIOD = Duration.ofSeconds(10);

    private final SocialAccountRepository socialAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PendingSignupRepository pendingSignupRepository;
    private final AccessTokenIssuer accessTokenIssuer;
    private final TokenProperties tokenProperties;
    private final UserRegistrar userRegistrar;
    private final UserFinder userFinder;
    private final Clock clock;

    @Override
    public LoginResult login(String provider, String sub) {
        AuthProvider authProvider = AuthProvider.from(provider);

        return socialAccountRepository.findByProviderAndSub(authProvider, sub)
                .map(account -> completeLogin(account.getUserId()))
                .orElseGet(() -> requireSignup(authProvider, sub));
    }

    @Override
    @Transactional
    public String signup(SignupCommand command) {
        PendingSignup pendingSignup = findPendingSignup(command.signupKey());
        validateNotSignedUp(pendingSignup);
        UUID userId = registerUser(command);

        SocialAccount socialAccount = SocialAccount.link(
                userId,
                pendingSignup.provider(),
                pendingSignup.sub(),
                clock.instant());

        socialAccountRepository.save(socialAccount);
        pendingSignupRepository.deleteBySignupKey(command.signupKey());

        return issueRefreshToken(userId);
    }

    @Override
    public RefreshResult refresh(String refreshToken) {
        RefreshToken presented = RefreshToken.parse(refreshToken)
                .orElseThrow(this::sessionExpired);

        UUID userId = refreshTokenRepository.findUserIdByFamilyId(presented.getFamilyId())
                .orElseThrow(this::sessionExpired);

        UserInfo user = userFinder.find(userId)
                .orElseThrow(this::sessionExpired);

        String accessToken = accessTokenIssuer.issue(userId, user.role());

        // 교체한 뒤에 실패하면 새 토큰을 받지 못한 사용자가 옛 토큰으로 다시 와서 도난으로 잡힌다. 그래서 마지막에 한다.
        RefreshToken rotated = rotate(presented);

        return new RefreshResult(accessToken, rotated.value(), user);
    }

    @Override
    public void logout(String refreshToken) {
        RefreshToken.parse(refreshToken)
                .map(RefreshToken::getFamilyId)
                .ifPresent(refreshTokenRepository::deleteByFamilyId);
    }

    private RefreshToken rotate(RefreshToken presented) {
        RefreshToken next = presented.rotate();

        boolean rotated = refreshTokenRepository.rotate(
                presented, next, tokenProperties.refreshTokenTtl(), ROTATION_GRACE_PERIOD);
        if (!rotated) {
            throw sessionExpired();
        }

        return next;
    }

    private BusinessException sessionExpired() {
        return new BusinessException(AuthErrorCode.SESSION_EXPIRED);
    }

    private LoginResult completeLogin(UUID userId) {
        return new LoginResult.LoginCompleted(issueRefreshToken(userId));
    }

    private String issueRefreshToken(UUID userId) {
        RefreshToken refreshToken = RefreshToken.issue();
        refreshTokenRepository.save(userId, refreshToken, tokenProperties.refreshTokenTtl());

        return refreshToken.value();
    }

    private LoginResult requireSignup(AuthProvider provider, String sub) {
        String signupKey = UUID.randomUUID().toString();
        pendingSignupRepository.save(signupKey, new PendingSignup(provider, sub), SIGNUP_TTL);

        return new LoginResult.SignupRequired(signupKey);
    }

    private PendingSignup findPendingSignup(String signupKey) {
        return Optional.ofNullable(signupKey)
                .flatMap(pendingSignupRepository::findBySignupKey)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.SIGNUP_EXPIRED));
    }

    /** 가입 화면을 여러 기기에서 열어 두면 다른 기기에서 먼저 가입했을 수 있다. */
    private void validateNotSignedUp(PendingSignup pendingSignup) {
        if (socialAccountRepository.findByProviderAndSub(pendingSignup.provider(), pendingSignup.sub()).isPresent()) {
            throw new BusinessException(AuthErrorCode.ALREADY_SIGNED_UP);
        }
    }

    private UUID registerUser(SignupCommand command) {
        RegisterUserCommand registerUserCommand = new RegisterUserCommand(
                command.workStart(),
                command.workEnd(),
                command.timeZone(),
                command.nickname(),
                command.city(),
                command.industry());

        return userRegistrar.register(registerUserCommand);
    }
}
