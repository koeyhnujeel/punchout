package com.zoonza.punchout.auth.internal.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTests {

	private final RefreshToken token = RefreshToken.issue();

	@Nested
	@DisplayName("발급할 때")
	class Issue {

		@Test
		void 로그인할_때마다_새로운_계열과_비밀값을_만든다() {
			RefreshToken another = RefreshToken.issue();

			assertThat(another.getFamilyId()).isNotEqualTo(token.getFamilyId());
			assertThat(another.getSecret()).isNotEqualTo(token.getSecret());
		}

		@Test
		void 비밀값은_추측할_수_없도록_32바이트_난수로_만든다() {
			assertThat(Base64.getUrlDecoder().decode(token.getSecret())).hasSize(32);
		}

		@Test
		void 토큰_값은_계열과_비밀값을_점으로_이어_쿠키에_담을_수_있게_만든다() {
			assertThat(token.value())
					.isEqualTo(token.getFamilyId() + "." + token.getSecret())
					.matches("[0-9a-f-]{36}\\.[A-Za-z0-9_-]+");
		}
	}

	@Test
	void 교체하면_같은_계열을_유지하면서_비밀값만_새로_바꾼다() {
		RefreshToken rotated = token.rotate();

		assertThat(rotated.getFamilyId()).isEqualTo(token.getFamilyId());
		assertThat(rotated.getSecret()).isNotEqualTo(token.getSecret());
	}

	@Test
	void 저장된_로그인이_끊기지_않도록_비밀값의_SHA256_해시_방식을_유지한다() {
		RefreshToken fixed = RefreshToken.parse("0b2f4c1e-8f0a-4a53-9d0e-0f4f0c1f2a3b.secret").orElseThrow();

		assertThat(fixed.hash()).isEqualTo("2bb80d537b1da3e38bd30361aa855686bde0eacd7162fef6a25fe97bf527a25b");
	}

	@Nested
	@DisplayName("쿠키 값에서 읽을 때")
	class Parse {

		@Test
		void 발급한_토큰_값을_그대로_되살린다() {
			assertThat(RefreshToken.parse(token.value()))
					.hasValueSatisfying(parsed -> assertThat(parsed).usingRecursiveComparison().isEqualTo(token));
		}

		@ParameterizedTest
		@NullSource
		@ValueSource(strings = {"", "no-dot", "not-a-uuid.secret", "0b2f4c1e-8f0a-4a53-9d0e-0f4f0c1f2a3b.", ".secret"})
		void 형식이_틀린_값은_읽지_않는다(String value) {
			assertThat(RefreshToken.parse(value)).isEmpty();
		}
	}
}
