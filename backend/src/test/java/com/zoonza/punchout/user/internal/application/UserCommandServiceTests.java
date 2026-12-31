package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.internal.domain.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static com.zoonza.punchout.user.internal.fixture.RegisterUserCommandFixture.registerCommand;
import static com.zoonza.punchout.user.internal.fixture.RegisterUserCommandFixture.registerCommandWithNickname;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.weekdaySchedule;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class UserCommandServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-24T09:00:00Z");
	private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

	private final FakeUserRepository userRepository = new FakeUserRepository();
	private final UserCommandService userCommandService = new UserCommandService(CLOCK, userRepository);

	@Test
	void 입력한_내용에_평일_근무와_가입_시각을_채워_일반_회원으로_저장한다() {
		UUID userId = userCommandService.register(registerCommand("new_york_ny", "real_estate"));

		User saved = userRepository.get(userId);
		assertThat(saved.getRole()).isEqualTo(UserRole.MEMBER);
		assertThat(saved.getCreatedAt()).isEqualTo(NOW);
		assertThat(saved.getProfile().getNickname()).isEqualTo(new Nickname("jake.exe"));
		assertThat(saved.getProfile().getCity()).isEqualTo(City.NEW_YORK_NY);
		assertThat(saved.getProfile().getIndustry()).isEqualTo(Industry.REAL_ESTATE);
		assertThat(saved.getProfile().getWorkSchedule()).isEqualTo(weekdaySchedule());
	}

	@Test
	void 도시와_업계를_고르지_않아도_가입할_수_있다() {
		UUID userId = userCommandService.register(registerCommand(null, null));

		User saved = userRepository.get(userId);
		assertThat(saved.getProfile().getCity()).isNull();
		assertThat(saved.getProfile().getIndustry()).isNull();
	}

	@Test
	void 입력이_규칙에_맞지_않으면_저장하지_않고_거절한다() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> userCommandService.register(registerCommandWithNickname("ab")))
				.withMessageContaining("3~24자");

		assertThat(userRepository.isEmpty()).isTrue();
	}
}
