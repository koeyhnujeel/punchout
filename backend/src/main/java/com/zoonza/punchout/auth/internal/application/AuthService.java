package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.auth.internal.domain.*;
import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.api.UserRegistration;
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

    private final SocialAccountRepository socialAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PendingSignupRepository pendingSignupRepository;
    private final UserRegistration userRegistration;
    private final TokenProperties tokenProperties;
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

    private UUID registerUser(SignupCommand command) {
        RegisterUserCommand registerUserCommand = new RegisterUserCommand(
                command.workStart(),
                command.workEnd(),
                command.timeZone(),
                command.city(),
                command.industry());

        return userRegistration.register(registerUserCommand);
    }
}
