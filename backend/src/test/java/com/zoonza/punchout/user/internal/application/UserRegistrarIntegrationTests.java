package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.testcontainers.MySqlTest;
import com.zoonza.punchout.user.api.UserRegistrar;
import com.zoonza.punchout.user.internal.domain.City;
import com.zoonza.punchout.user.internal.domain.Industry;
import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.infrastructure.persistence.JpaUserRepository;
import com.zoonza.punchout.user.internal.infrastructure.persistence.UserJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static com.zoonza.punchout.user.internal.fixture.RegisterUserCommandFixture.registerCommand;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.weekdaySchedule;
import static org.assertj.core.api.Assertions.assertThat;

@MySqlTest
class UserRegistrarIntegrationTests {

	private static final Instant NOW = Instant.parse("2026-12-24T09:00:00Z");

	@Autowired
	UserJpaRepository jpaRepository;

	@Autowired
	TestEntityManager entityManager;

	@Test
	void 가입한_회원을_돌려받은_ID로_데이터베이스에서_다시_찾을_수_있다() {
		UserRegistrar userRegistrar = new UserCommandService(
				Clock.fixed(NOW, ZoneOffset.UTC), new JpaUserRepository(jpaRepository));

		UUID userId = userRegistrar.register(registerCommand("new_york_ny", "real_estate"));
		entityManager.flush();
		entityManager.clear();

		User found = entityManager.find(User.class, userId);
		assertThat(found.getCreatedAt()).isEqualTo(NOW);
		assertThat(found.getProfile().getNickname().value()).isEqualTo("jake.exe");
		assertThat(found.getProfile().getCity()).isEqualTo(City.NEW_YORK_NY);
		assertThat(found.getProfile().getIndustry()).isEqualTo(Industry.REAL_ESTATE);
		assertThat(found.getProfile().getWorkSchedule()).isEqualTo(weekdaySchedule());
	}
}
