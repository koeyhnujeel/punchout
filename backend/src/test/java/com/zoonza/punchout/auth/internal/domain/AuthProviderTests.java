package com.zoonza.punchout.auth.internal.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AuthProviderTests {

	@Test
	void 구글_로그인을_지원한다() {
		assertThat(AuthProvider.from("google")).isEqualTo(AuthProvider.GOOGLE);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"github", "GOOGLE", ""})
	void 지원하지_않는_로그인_제공자는_거절한다(String provider) {
		assertThatIllegalArgumentException().isThrownBy(() -> AuthProvider.from(provider))
				.withMessageContaining("Unsupported auth provider");
	}
}
