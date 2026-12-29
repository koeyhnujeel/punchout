package com.zoonza.punchout.user.internal.fixture;

import com.zoonza.punchout.user.api.RegisterUserCommand;

import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;

public final class RegisterUserCommandFixture {

	private RegisterUserCommandFixture() {
	}

	/** 뉴욕에서 9시부터 5시 반까지 일하고 닉네임을 jake.exe로 정한 사람의 가입 요청 */
	public static RegisterUserCommand registerCommand(String city, String industry) {
		return new RegisterUserCommand(WORK_START, WORK_END, NEW_YORK, "jake.exe", city, industry);
	}

	public static RegisterUserCommand registerCommandWithNickname(String nickname) {
		return new RegisterUserCommand(WORK_START, WORK_END, NEW_YORK, nickname, "new_york_ny", "real_estate");
	}
}
