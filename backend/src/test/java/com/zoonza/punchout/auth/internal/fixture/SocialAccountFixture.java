package com.zoonza.punchout.auth.internal.fixture;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.SocialAccount;

import java.time.Instant;
import java.util.UUID;

public final class SocialAccountFixture {

	/** MySQL DATETIME(6)이 보존하는 마이크로초까지 채운 시각 */
	public static final Instant LINKED_AT = Instant.parse("2026-12-22T22:00:00.123456Z");

	private SocialAccountFixture() {
	}

	public static SocialAccount googleAccount(UUID userId, String sub) {
		return SocialAccount.link(userId, AuthProvider.GOOGLE, sub, LINKED_AT);
	}
}
