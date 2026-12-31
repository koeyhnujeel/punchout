package com.zoonza.punchout.user.internal.domain;

import org.junit.jupiter.api.Test;

import static com.zoonza.punchout.user.internal.fixture.UserFixture.REGISTERED_AT;
import static com.zoonza.punchout.user.internal.fixture.UserFixture.memberWithoutCityAndIndustry;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;
import static org.assertj.core.api.Assertions.*;

class UserTests {

	@Test
	void 가입하면_입력한_프로필과_평일_근무_일정을_가진_일반_회원이_된다() {
		User user = User.register(
				WORK_START, WORK_END, NEW_YORK, "jake.exe", "new_york_ny", "finance", REGISTERED_AT);

		assertThat(user.getRole()).isEqualTo(UserRole.MEMBER);
		assertThat(user.getCreatedAt()).isEqualTo(REGISTERED_AT);
		assertThat(user.getDeletedAt()).isNull();
		assertThat(user.getProfile().getNickname()).isEqualTo(new Nickname("jake.exe"));
		assertThat(user.getProfile().getCity()).isEqualTo(City.NEW_YORK_NY);
		assertThat(user.getProfile().getIndustry()).isEqualTo(Industry.FINANCE);
		assertThat(user.getProfile().getWorkSchedule()).isEqualTo(weekdaySchedule());
	}

	@Test
	void 도시와_업계를_밝히지_않아도_가입할_수_있다() {
		User user = memberWithoutCityAndIndustry("jake.exe");

		assertThat(user.getProfile().getCity()).isNull();
		assertThat(user.getProfile().getIndustry()).isNull();
	}

	@Test
	void 닉네임이_없으면_가입할_수_없다() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> User.register(WORK_START, WORK_END, NEW_YORK, null, null, null, REGISTERED_AT))
				.withMessageContaining("닉네임");
	}

	@Test
	void 출근_시각이_없으면_가입할_수_없다() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> User.register(null, WORK_END, NEW_YORK, "jake.exe", null, null, REGISTERED_AT))
				.withMessageContaining("출근 시각");
	}

	@Test
	void 가입_시각이_없으면_가입할_수_없다() {
		assertThatNullPointerException()
				.isThrownBy(() -> User.register(WORK_START, WORK_END, NEW_YORK, "jake.exe", null, null, null))
				.withMessageContaining("created at");
	}
}
