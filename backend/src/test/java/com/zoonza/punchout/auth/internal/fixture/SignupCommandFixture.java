package com.zoonza.punchout.auth.internal.fixture;

import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;

import java.time.LocalTime;
import java.time.ZoneId;

public final class SignupCommandFixture {

	private SignupCommandFixture() {
	}

	/** 9시부터 5시 반까지 일하고, 업계와 도시를 서로 다른 값으로 고른 사람의 가입 요청 */
	public static SignupCommand signupCommand(String signupKey) {
		return new SignupCommand(signupKey, LocalTime.of(9, 0), LocalTime.of(17, 30),
				ZoneId.of("America/New_York"), "new_york_ny", "finance");
	}
}
