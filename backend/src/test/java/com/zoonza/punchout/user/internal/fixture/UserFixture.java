package com.zoonza.punchout.user.internal.fixture;

import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.domain.WorkSchedule;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;

public final class UserFixture {

	/** MySQL DATETIME(6)이 보존하는 마이크로초까지 채운 시각 */
	public static final Instant REGISTERED_AT = Instant.parse("2026-12-22T22:00:00.123456Z");

	private UserFixture() {
	}

	/** 뉴욕의 부동산 업계에서 평일에 일하는 회원 */
	public static User member(String nickname) {
		return User.register(WORK_START, WORK_END, NEW_YORK, nickname, "new_york_ny", "real_estate", REGISTERED_AT);
	}

	/** 가입하면 늘 평일 근무로 시작하고 고치는 기능이 아직 없어서, 다른 근무 일정은 직접 넣는다. */
	public static User member(String nickname, WorkSchedule workSchedule) {
		User user = member(nickname);
		ReflectionTestUtils.setField(user.getProfile(), "workSchedule", workSchedule);
		return user;
	}

	public static User memberWithoutCityAndIndustry(String nickname) {
		return User.register(WORK_START, WORK_END, NEW_YORK, nickname, null, null, REGISTERED_AT);
	}

	/** 탈퇴 기능이 아직 없어서, 프로필이 지워지고 탈퇴 시각만 남은 상태를 직접 만든다. */
	public static User withdrawn(User user) {
		ReflectionTestUtils.setField(user, "profile", null);
		ReflectionTestUtils.setField(user, "deletedAt", REGISTERED_AT.plusSeconds(60));
		return user;
	}
}
