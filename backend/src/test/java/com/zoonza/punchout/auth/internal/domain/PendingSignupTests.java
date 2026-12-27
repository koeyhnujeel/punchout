package com.zoonza.punchout.auth.internal.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class PendingSignupTests {

	@Test
	void 필수_값이_하나라도_없으면_만들_수_없다() {
		assertThatNullPointerException().isThrownBy(() -> new PendingSignup(null, "google-1"))
				.withMessageContaining("로그인 제공자");
		assertThatNullPointerException().isThrownBy(() -> new PendingSignup(AuthProvider.GOOGLE, null))
				.withMessageContaining("회원 식별자");
	}
}
