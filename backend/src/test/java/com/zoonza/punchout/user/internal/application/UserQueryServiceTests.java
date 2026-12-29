package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.api.UserInfo;
import com.zoonza.punchout.user.internal.domain.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static com.zoonza.punchout.user.internal.application.SpyUserRepository.firstNicknamesTaken;
import static com.zoonza.punchout.user.internal.fixture.UserFixture.member;
import static com.zoonza.punchout.user.internal.fixture.UserFixture.withdrawn;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class UserQueryServiceTests {

	private final FakeUserRepository userRepository = new FakeUserRepository();
	private final UserQueryService userQueryService = new UserQueryService(userRepository);

	@Test
	void 회원의_역할과_닉네임과_출퇴근_시각과_시간대를_알려준다() {
		User user = userRepository.save(member("jake.exe"));

		assertThat(userQueryService.find(user.getId()))
				.contains(new UserInfo("MEMBER", "jake.exe", WORK_START, WORK_END, NEW_YORK));
	}

	@Test
	void 없거나_탈퇴한_회원은_찾지_못한다() {
		User user = withdrawn(userRepository.save(member("jake.exe")));

		assertThat(userQueryService.find(user.getId())).isEmpty();
		assertThat(userQueryService.find(UUID.randomUUID())).isEmpty();
	}

	@Nested
	@DisplayName("닉네임을 제안할 때")
	class WhenSuggestingNickname {

		@ParameterizedTest
		@ValueSource(ints = {0, 1, 4})
		void 이미_쓰는_닉네임은_건너뛰고_아무도_쓰지_않는_것을_제안한다(int takenCount) {
			SpyUserRepository userRepository = firstNicknamesTaken(takenCount);

			String suggested = new UserQueryService(userRepository).suggestNickname();

			assertThat(userRepository.askedNicknames()).hasSize(takenCount + 1);
			assertThat(suggested).isEqualTo(userRepository.askedNicknames().getLast().value());
		}

		@Test
		void 다섯_번_연속으로_겹치면_더_뽑지_않고_실패한다() {
			SpyUserRepository userRepository = firstNicknamesTaken(5);

			assertThatIllegalStateException()
					.isThrownBy(() -> new UserQueryService(userRepository).suggestNickname())
					.withMessageContaining("닉네임 생성에 실패");

			assertThat(userRepository.askedNicknames()).hasSize(5);
		}
	}
}
