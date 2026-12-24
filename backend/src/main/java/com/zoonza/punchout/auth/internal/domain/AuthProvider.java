package com.zoonza.punchout.auth.internal.domain;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AuthProvider {
	GOOGLE("google");

	@EnumeratedValue
    private final String value;

	public static AuthProvider from(String value) {
		for (AuthProvider authProvider : AuthProvider.values()) {
			if (authProvider.value.equals(value)) {
				return authProvider;
			}
		}

		throw new IllegalArgumentException("Unsupported auth provider: " + value);
	}
}
