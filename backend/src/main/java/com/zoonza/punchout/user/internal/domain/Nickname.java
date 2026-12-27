package com.zoonza.punchout.user.internal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.regex.Pattern;

@Embeddable
public record Nickname(
		@Column(name = "nickname", nullable = false, length = MAX_LENGTH)
		String value) {
	private static final int MIN_LENGTH = 3;
	private static final int MAX_LENGTH = 24;
	private static final Pattern ALLOWED_CHARACTERS = Pattern.compile("[A-Za-z0-9_.]+");

	public Nickname {
		Objects.requireNonNull(value, "닉네임은 필수입니다");
		validateNotBlank(value);
		validateLength(value);
		validateCharacters(value);
	}

	private static void validateNotBlank(String value) {
		if (value.isBlank()) {
			throw new IllegalArgumentException("닉네임은 비어 있을 수 없습니다");
		}
	}

	private static void validateLength(String value) {
		if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
			throw new IllegalArgumentException("닉네임은 %d~%d자여야 합니다".formatted(MIN_LENGTH, MAX_LENGTH));
		}
	}

	private static void validateCharacters(String value) {
		if (!ALLOWED_CHARACTERS.matcher(value).matches()) {
			throw new IllegalArgumentException("닉네임은 영문, 숫자, 밑줄, 마침표만 사용할 수 있습니다");
		}
	}
}
