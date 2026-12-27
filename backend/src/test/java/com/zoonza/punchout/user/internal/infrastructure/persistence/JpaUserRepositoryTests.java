package com.zoonza.punchout.user.internal.infrastructure.persistence;

import com.zoonza.punchout.testcontainers.MySqlTest;
import com.zoonza.punchout.user.internal.domain.Nickname;
import com.zoonza.punchout.user.internal.domain.User;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static com.zoonza.punchout.user.internal.fixture.UserFixture.member;
import static com.zoonza.punchout.user.internal.fixture.UserFixture.withdrawn;
import static org.assertj.core.api.Assertions.assertThat;

@MySqlTest
class JpaUserRepositoryTests {

	@Autowired
	UserJpaRepository jpaRepository;

	@Autowired
	TestEntityManager entityManager;

	JpaUserRepository userRepository;

	@BeforeEach
	void 닉네임이_jake_exe인_회원을_저장해_둔다() {
		userRepository = new JpaUserRepository(jpaRepository);
		userRepository.save(member("jake.exe"));
	}

	@Test
	void 다른_회원이_쓰는_닉네임은_이미_있다고_답한다() {
		assertThat(userRepository.existsByNickname(new Nickname("jake.exe"))).isTrue();
	}

	@Test
	void 대소문자만_다른_닉네임도_이미_있다고_답한다() {
		assertThat(userRepository.existsByNickname(new Nickname("JAKE.exe"))).isTrue();
	}

	@Test
	void 아무도_쓰지_않는_닉네임은_없다고_답한다() {
		assertThat(userRepository.existsByNickname(new Nickname("dana_k"))).isFalse();
	}

	@Test
	void 탈퇴하지_않은_회원만_ID로_찾는다() {
		User active = userRepository.save(member("dana_k"));
		User left = userRepository.save(member("left.exe"));
		userRepository.save(withdrawn(left));

		assertThat(userRepository.findActiveById(active.getId())).contains(active);
		assertThat(userRepository.findActiveById(left.getId())).isEmpty();
	}

	@Test
	void 회원을_ID로_찾으면_프로필도_한_번에_가져온다() {
		User saved = userRepository.save(member("dana_k"));
		entityManager.flush();
		entityManager.clear();

		User found = userRepository.findActiveById(saved.getId()).orElseThrow();

		assertThat(Hibernate.isInitialized(found.getProfile())).isTrue();
	}
}
