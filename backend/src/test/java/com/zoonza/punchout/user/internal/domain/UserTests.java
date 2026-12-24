package com.zoonza.punchout.user.internal.domain;

import org.junit.jupiter.api.Test;

import static com.zoonza.punchout.user.internal.fixture.UserFixture.REGISTERED_AT;
import static com.zoonza.punchout.user.internal.fixture.UserFixture.memberWithoutCityAndIndustry;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.weekdaySchedule;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class UserTests {

	private static final Nickname NICKNAME = new Nickname("jake.exe");

	@Test
	void 가입하면_입력한_프로필을_가진_일반_회원이_된다() {
		User user = User.register(NICKNAME, City.NEW_YORK_NY, Industry.TECH, weekdaySchedule(), REGISTERED_AT);

		assertThat(user.getRole()).isEqualTo(UserRole.MEMBER);
		assertThat(user.getCreatedAt()).isEqualTo(REGISTERED_AT);
		assertThat(user.getDeletedAt()).isNull();
		assertThat(user.getProfile().getNickname()).isEqualTo(NICKNAME);
		assertThat(user.getProfile().getCity()).isEqualTo(City.NEW_YORK_NY);
		assertThat(user.getProfile().getIndustry()).isEqualTo(Industry.TECH);
		assertThat(user.getProfile().getWorkSchedule()).isEqualTo(weekdaySchedule());
	}

	@Test
	void 도시와_업계를_밝히지_않아도_가입할_수_있다() {
		User user = memberWithoutCityAndIndustry("jake.exe");

		assertThat(user.getProfile().getCity()).isNull();
		assertThat(user.getProfile().getIndustry()).isNull();
	}

	@Test
	void 닉네임과_근무_일정과_가입_시각_중_하나라도_없으면_가입할_수_없다() {
		assertThatNullPointerException()
				.isThrownBy(() -> User.register(null, null, null, weekdaySchedule(), REGISTERED_AT))
				.withMessageContaining("nickname");
		assertThatNullPointerException()
				.isThrownBy(() -> User.register(NICKNAME, null, null, null, REGISTERED_AT))
				.withMessageContaining("workSchedule");
		assertThatNullPointerException()
				.isThrownBy(() -> User.register(NICKNAME, null, null, weekdaySchedule(), null))
				.withMessageContaining("created at");
	}
}
