package com.zoonza.punchout.user.internal.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class NicknameTests {

	@ParameterizedTest
	@ValueSource(strings = {"abc", "jake.exe", "Inmate_42", "abcdefghijklmnopqrstuvwx"})
	void 영문과_숫자와_밑줄과_마침표로_3자에서_24자까지_지을_수_있다(String value) {
		assertThat(new Nickname(value).value()).isEqualTo(value);
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "   "})
	void 비어_있는_닉네임은_쓸_수_없다(String value) {
		assertThatIllegalArgumentException().isThrownBy(() -> new Nickname(value))
				.withMessageContaining("비어 있을 수 없습니다");
	}

	@Test
	void 닉네임이_없으면_우리_버그로_본다() {
		assertThatNullPointerException().isThrownBy(() -> new Nickname(null)).withMessageContaining("닉네임");
	}

	@ParameterizedTest
	@ValueSource(strings = {"ab", "abcdefghijklmnopqrstuvwxy"})
	void 너무_짧거나_긴_닉네임은_쓸_수_없다(String value) {
		assertThatIllegalArgumentException().isThrownBy(() -> new Nickname(value))
				.withMessageContaining("3~24자");
	}

	@ParameterizedTest
	@ValueSource(strings = {"has space", "닉네임입니다", "jake-exe", "jake.exe\n"})
	void 허용하지_않는_문자가_섞인_닉네임은_쓸_수_없다(String value) {
		assertThatIllegalArgumentException().isThrownBy(() -> new Nickname(value))
				.withMessageContaining("사용할 수 있습니다");
	}
}
