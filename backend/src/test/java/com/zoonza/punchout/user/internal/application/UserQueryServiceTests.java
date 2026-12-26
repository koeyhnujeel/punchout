package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.api.UserInfo;
import com.zoonza.punchout.user.internal.domain.User;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.zoonza.punchout.user.internal.fixture.UserFixture.member;
import static com.zoonza.punchout.user.internal.fixture.UserFixture.withdrawn;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;
import static org.assertj.core.api.Assertions.assertThat;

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
}
