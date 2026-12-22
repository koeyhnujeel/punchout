package com.zoonza.punchout.account.internal.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class NicknameTests {

	@ParameterizedTest
	@ValueSource(strings = {"abc", "jake.exe", "Inmate_42", "abcdefghijklmnopqrstuvwx"})
	void acceptsValidNickname(String value) {
		assertThat(new Nickname(value).value()).isEqualTo(value);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", "   "})
	void rejectsBlank(String value) {
		assertThatIllegalArgumentException().isThrownBy(() -> new Nickname(value))
				.withMessageContaining("비어 있을 수 없습니다");
	}

	@ParameterizedTest
	@ValueSource(strings = {"ab", "abcdefghijklmnopqrstuvwxy"})
	void rejectsInvalidLength(String value) {
		assertThatIllegalArgumentException().isThrownBy(() -> new Nickname(value))
				.withMessageContaining("3~24자");
	}

	@ParameterizedTest
	@ValueSource(strings = {"has space", "닉네임입니다", "jake-exe", "jake.exe\n"})
	void rejectsDisallowedCharacters(String value) {
		assertThatIllegalArgumentException().isThrownBy(() -> new Nickname(value))
				.withMessageContaining("사용할 수 있습니다");
	}
}
