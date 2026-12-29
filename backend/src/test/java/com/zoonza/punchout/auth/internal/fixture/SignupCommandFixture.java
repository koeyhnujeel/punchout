package com.zoonza.punchout.auth.internal.fixture;

import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

public final class SignupCommandFixture {

	private SignupCommandFixture() {
	}

	/** 9시부터 5시 반까지 일하고, 업계와 도시를 서로 다른 값으로 고른 사람의 가입 요청. 닉네임은 매번 다르다. */
	public static SignupCommand signupCommand(String signupKey) {
		return new SignupCommand(signupKey, LocalTime.of(9, 0), LocalTime.of(17, 30),
				ZoneId.of("America/New_York"), uniqueNickname(), "new_york_ny", "finance");
	}

	/** 롤백되지 않는 테스트끼리 닉네임이 겹치지 않게 한다. */
	public static String uniqueNickname() {
		return UUID.randomUUID().toString().replace("-", "").substring(0, 24);
	}
}
