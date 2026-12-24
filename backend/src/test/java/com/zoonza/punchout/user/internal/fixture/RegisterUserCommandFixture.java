package com.zoonza.punchout.user.internal.fixture;

import com.zoonza.punchout.user.api.RegisterUserCommand;

import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;

public final class RegisterUserCommandFixture {

	private RegisterUserCommandFixture() {
	}

	/** 뉴욕의 부동산 업계에서 9시부터 5시 반까지 일하는 사람의 가입 요청 */
	public static RegisterUserCommand registerCommand() {
		return registerCommand("new_york_ny", "real_estate");
	}

	public static RegisterUserCommand registerCommand(String city, String industry) {
		return new RegisterUserCommand(WORK_START, WORK_END, NEW_YORK, city, industry);
	}
}
