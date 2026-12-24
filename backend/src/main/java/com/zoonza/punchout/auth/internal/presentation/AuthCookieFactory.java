package com.zoonza.punchout.auth.internal.presentation;

import com.zoonza.punchout.auth.internal.application.TokenProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class AuthCookieFactory {
    public static final String REFRESH_TOKEN = "refresh_token";
    public static final String SIGNUP_KEY = "signup_key";

    private final TokenProperties tokenProperties;

    public ResponseCookie refreshToken(String value) {
        return secureCookie(REFRESH_TOKEN, value)
                .maxAge(tokenProperties.refreshTokenTtl())
                .build();
    }

    public ResponseCookie signupKey(String value) {
        return secureCookie(SIGNUP_KEY, value).build();
    }

    public ResponseCookie expiredRefreshToken() {
        return expired(REFRESH_TOKEN);
    }

    public ResponseCookie expiredSignupKey() {
        return expired(SIGNUP_KEY);
    }

    private ResponseCookie expired(String name) {
        return secureCookie(name, "")
                .maxAge(Duration.ZERO)
                .build();
    }

    private ResponseCookie.ResponseCookieBuilder secureCookie(String name, String value) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/");
    }
}
