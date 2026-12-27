package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.internal.domain.City;
import com.zoonza.punchout.user.internal.domain.Industry;
import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.domain.UserErrorCode;
import com.zoonza.punchout.user.internal.domain.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.stream.Stream;

import static com.zoonza.punchout.user.internal.application.SpyUserRepository.firstNicknamesTaken;
import static com.zoonza.punchout.user.internal.fixture.RegisterUserCommandFixture.registerCommand;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.NEW_YORK;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.WORK_END;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.WORK_START;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.weekdaySchedule;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class UserCommandServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-24T09:00:00Z");
	private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

	private final FakeUserRepository userRepository = new FakeUserRepository();
	private final UserCommandService userCommandService = new UserCommandService(userRepository, CLOCK);

	@Test
	void 입력한_내용에_평일_근무와_가입_시각을_채워_일반_회원으로_저장한다() {
		UUID userId = userCommandService.register(registerCommand("new_york_ny", "real_estate"));

		User saved = userRepository.get(userId);
		assertThat(saved.getRole()).isEqualTo(UserRole.MEMBER);
		assertThat(saved.getCreatedAt()).isEqualTo(NOW);
		assertThat(saved.getProfile().getNickname()).isNotNull();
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
	void 잘못된_입력을_보내면_저장하지_않고_무엇이_틀렸는지_원인을_담아_거절한다(
			RegisterUserCommand command, String expectedCause) {
		assertThatExceptionOfType(BusinessException.class)
				.isThrownBy(() -> userCommandService.register(command))
				.satisfies(e -> assertThat(e.getErrorCode()).isEqualTo(UserErrorCode.INVALID_USER_INFO))
				.havingCause().withMessageContaining(expectedCause);

		assertThat(userRepository.isEmpty()).isTrue();
	}

	static Stream<Arguments> 잘못된_입력을_보내면_저장하지_않고_무엇이_틀렸는지_원인을_담아_거절한다() {
		return Stream.of(
				arguments(registerCommand("atlantis", "real_estate"), "atlantis"),
				arguments(registerCommand("new_york_ny", "piracy"), "piracy"),
				arguments(new RegisterUserCommand(WORK_START, WORK_START, NEW_YORK, null, null), "같을 수 없습니다"),
				arguments(new RegisterUserCommand(WORK_START, WORK_END, ZoneOffset.ofHours(-5), null, null), "-05:00"));
	}

	@Test
	void 필수_값이_없는_채로_불리면_입력_오류가_아니라_우리_버그로_본다() {
		assertThatNullPointerException().isThrownBy(() -> userCommandService.register(
				new RegisterUserCommand(null, WORK_END, NEW_YORK, null, null)));
	}

	@Nested
	@DisplayName("뽑은 닉네임이 이미 쓰이고 있으면")
	class WhenNicknameIsTaken {

		@ParameterizedTest
		@ValueSource(ints = {1, 4})
		void 아무도_쓰지_않는_닉네임이_나올_때까지_다시_뽑아_저장한다(int takenCount) {
			SpyUserRepository userRepository = firstNicknamesTaken(takenCount);

			UUID userId = new UserCommandService(userRepository, CLOCK).register(registerCommand());

			assertThat(userRepository.askedNicknames()).hasSize(takenCount + 1);
			assertThat(userRepository.get(userId).getProfile().getNickname())
					.isEqualTo(userRepository.askedNicknames().getLast());
		}

		@Test
		void 다섯_번_연속으로_겹치면_더_뽑지_않고_가입에_실패한다() {
			SpyUserRepository userRepository = firstNicknamesTaken(5);

			assertThatIllegalStateException()
					.isThrownBy(() -> new UserCommandService(userRepository, CLOCK).register(registerCommand()))
					.withMessageContaining("닉네임 생성에 실패");

			assertThat(userRepository.askedNicknames()).hasSize(5);
			assertThat(userRepository.isEmpty()).isTrue();
		}
	}
}
