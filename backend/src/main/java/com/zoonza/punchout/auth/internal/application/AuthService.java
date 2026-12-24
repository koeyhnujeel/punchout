package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.auth.internal.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {
    private final static Duration SIGNUP_TTL = Duration.ofMinutes(10);

    private final SocialAccountRepository socialAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PendingSignupRepository pendingSignupRepository;
    private final TokenProperties tokenProperties;

    @Override
    public LoginResult login(String provider, String sub) {
        AuthProvider authProvider = AuthProvider.from(provider);

        return socialAccountRepository.findByProviderAndSub(authProvider, sub)
                .map(account -> completeLogin(account.getUserId()))
                .orElseGet(() -> requireSignup(authProvider, sub));
    }

    private LoginResult completeLogin(UUID userId) {
        RefreshToken refreshToken = RefreshToken.issue();
        refreshTokenRepository.save(userId, refreshToken, tokenProperties.refreshTokenTtl());

        return new LoginResult.LoginCompleted(refreshToken.value());
    }

    private LoginResult requireSignup(AuthProvider provider, String sub) {
        String signupKey = UUID.randomUUID().toString();
        pendingSignupRepository.save(signupKey, new PendingSignup(provider, sub), SIGNUP_TTL);

        return new LoginResult.SignupRequired(signupKey);
    }
}
