package com.zoonza.punchout.user.internal.domain;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Industry {
	TECH("tech"),
	FINANCE("finance"),
	ACCOUNTING("accounting"),
	LEGAL("legal"),
	CONSULTING("consulting"),
	MARKETING("marketing"),
	MEDIA("media"),
	HEALTHCARE("healthcare"),
	EDUCATION("education"),
	GOVERNMENT("government"),
	NONPROFIT("nonprofit"),
	RETAIL("retail"),
	HOSPITALITY("hospitality"),
	MANUFACTURING("manufacturing"),
	CONSTRUCTION("construction"),
	REAL_ESTATE("real_estate"),
	LOGISTICS("logistics"),
	ENERGY("energy"),
	OTHER("other");

	@EnumeratedValue
	private final String code;

	public static Industry fromNullable(String code) {
		return code == null ? null : from(code);
	}

	private static Industry from(String code) {
		for (Industry industry : Industry.values()) {
			if (industry.code.equals(code)) {
				return industry;
			}
		}

		throw new IllegalArgumentException("Unknown industry code: " + code);
	}
}
