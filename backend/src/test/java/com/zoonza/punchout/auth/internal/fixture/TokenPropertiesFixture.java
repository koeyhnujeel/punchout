package com.zoonza.punchout.auth.internal.fixture;

import com.zoonza.punchout.auth.internal.application.TokenProperties;

import java.time.Duration;

public final class TokenPropertiesFixture {

	/** 테스트 전용 32바이트 키를 Base64로 인코딩한 값 */
	public static final String SECRET_KEY = "dGVzdC1vbmx5LXNlY3JldC1rZXktb2YtMzItYnl0ZXM=";
	public static final Duration ACCESS_TOKEN_TTL = Duration.ofMinutes(30);
	public static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(14);

	private TokenPropertiesFixture() {
	}

	public static TokenProperties tokenProperties() {
		return new TokenProperties(SECRET_KEY, ACCESS_TOKEN_TTL, REFRESH_TOKEN_TTL);
	}
}
