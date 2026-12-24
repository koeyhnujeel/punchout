package com.zoonza.punchout.auth.internal.fixture;

import com.zoonza.punchout.auth.internal.application.TokenProperties;

import java.time.Duration;

public final class TokenPropertiesFixture {

	public static final String SECRET_KEY = "test-only-secret-key";
	public static final Duration ACCESS_TOKEN_TTL = Duration.ofMinutes(30);
	public static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(14);

	private TokenPropertiesFixture() {
	}

	public static TokenProperties tokenProperties() {
		return new TokenProperties(SECRET_KEY, ACCESS_TOKEN_TTL, REFRESH_TOKEN_TTL);
	}
}
