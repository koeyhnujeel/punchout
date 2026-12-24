package com.zoonza.punchout.auth.internal.application;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("auth.token")
public record TokenProperties(
        String secretKey,
        Duration accessTokenTtl,
        Duration refreshTokenTtl) {

    @Override
    public String toString() {
        return "TokenProperties[accessTokenTtl=%s, refreshTokenTtl=%s]".formatted(accessTokenTtl, refreshTokenTtl);
    }
}
