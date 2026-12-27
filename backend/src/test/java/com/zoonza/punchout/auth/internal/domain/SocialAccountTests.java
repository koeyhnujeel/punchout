package com.zoonza.punchout.auth.internal.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class SocialAccountTests {

	private static final UUID USER_ID = UUID.randomUUID();
	private static final Instant NOW = Instant.parse("2026-12-24T09:00:00Z");

	@Test
	void 필수_값이_하나라도_없으면_연결할_수_없다() {
		assertThatNullPointerException()
				.isThrownBy(() -> SocialAccount.link(null, AuthProvider.GOOGLE, "google-1", NOW))
				.withMessageContaining("회원 ID");
		assertThatNullPointerException()
				.isThrownBy(() -> SocialAccount.link(USER_ID, null, "google-1", NOW))
				.withMessageContaining("로그인 제공자");
		assertThatNullPointerException()
				.isThrownBy(() -> SocialAccount.link(USER_ID, AuthProvider.GOOGLE, null, NOW))
				.withMessageContaining("회원 식별자");
		assertThatNullPointerException()
				.isThrownBy(() -> SocialAccount.link(USER_ID, AuthProvider.GOOGLE, "google-1", null))
				.withMessageContaining("연결 시각");
	}
}
