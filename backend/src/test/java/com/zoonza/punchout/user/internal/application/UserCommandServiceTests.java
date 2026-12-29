package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.internal.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.stream.Stream;

import static com.zoonza.punchout.user.internal.fixture.RegisterUserCommandFixture.registerCommand;
import static com.zoonza.punchout.user.internal.fixture.RegisterUserCommandFixture.registerCommandWithNickname;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.params.provider.Arguments.arguments;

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

	@ParameterizedTest
	@MethodSource
	void 잘못된_입력을_보내면_저장하지_않고_무엇이_틀렸는지_알리며_거절한다(
			RegisterUserCommand command, String expectedMessage) {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> userCommandService.register(command))
				.withMessageContaining(expectedMessage);

		assertThat(userRepository.isEmpty()).isTrue();
	}

	static Stream<Arguments> 잘못된_입력을_보내면_저장하지_않고_무엇이_틀렸는지_알리며_거절한다() {
		return Stream.of(
				arguments(registerCommandWithNickname("ab"), "3~24자"),
				arguments(registerCommand("atlantis", "real_estate"), "atlantis"),
				arguments(registerCommand("new_york_ny", "piracy"), "piracy"),
				arguments(new RegisterUserCommand(WORK_START, WORK_START, NEW_YORK, "jake.exe", null, null), "같을 수 없습니다"),
				arguments(new RegisterUserCommand(WORK_START, WORK_END, ZoneOffset.ofHours(-5), "jake.exe", null, null), "-05:00"));
	}
}
