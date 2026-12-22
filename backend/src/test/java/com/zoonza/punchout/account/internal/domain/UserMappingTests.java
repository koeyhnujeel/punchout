package com.zoonza.punchout.account.internal.domain;

import com.zoonza.punchout.testcontainers.MySqlContainerConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MySqlContainerConfiguration.class)
class UserMappingTests {

	private static final Instant NOW = Instant.parse("2026-12-22T22:00:00.123456Z");
	private static final WorkSchedule SCHEDULE = new WorkSchedule(ZoneId.of("America/New_York"),
			LocalTime.of(9, 0), LocalTime.of(17, 30), Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY));

	@Autowired
	TestEntityManager entityManager;

	@Test
	void savesAndLoadsMemberWithProfile() {
		User found = saveAndReload(member("google-1", "jake.exe"));

		assertThat(found.getId().version()).isEqualTo(7);
		assertThat(found.getRole()).isEqualTo(UserRole.MEMBER);
		assertThat(found.getProvider()).isEqualTo(AuthProvider.GOOGLE);
		assertThat(found.getSub()).isEqualTo("google-1");
		assertThat(found.getCreatedAt()).isEqualTo(NOW);
		assertThat(found.getUpdatedAt()).isNotNull();
		assertThat(found.getProfile().getNickname()).isEqualTo(new Nickname("jake.exe"));
		assertThat(found.getProfile().getWorkSchedule()).isEqualTo(SCHEDULE);
		assertThat(found.getProfile().getUpdatedAt()).isNotNull();
	}

	@Test
	void storesLocalTimeWithoutZoneConversion() {
		saveAndReload(member("google-1", "jake.exe"));

		assertThat(entityManager.getEntityManager().createNativeQuery("""
				SELECT CONCAT_WS('|', time_zone, work_start, work_end, workdays) FROM user_profiles
				""").getSingleResult()).isEqualTo("America/New_York|09:00:00|17:30:00|69");
	}

	@Test
	void storesIndustryAsCode() {
		User user = member("google-1", "jake.exe");
		ReflectionTestUtils.setField(user.getProfile(), "industry", Industry.REAL_ESTATE);
		ReflectionTestUtils.setField(user.getProfile(), "industryAnsweredAt", NOW);

		assertThat(saveAndReload(user).getProfile().getIndustry()).isEqualTo(Industry.REAL_ESTATE);
		assertThat(entityManager.getEntityManager().createNativeQuery("SELECT industry FROM user_profiles")
				.getSingleResult()).isEqualTo("real_estate");
	}

	@Test
	void allowsManyDeletedUsersWithoutProvider() {
		entityManager.persistAndFlush(anonymize(entityManager.persistAndFlush(member("google-1", "jake.exe"))));
		entityManager.persistAndFlush(anonymize(entityManager.persistAndFlush(member("google-2", "dana_k"))));
	}

	@Test
	void rejectsDuplicateProviderAndSub() {
		entityManager.persistAndFlush(member("google-1", "jake.exe"));

		assertThatThrownBy(() -> entityManager.persistAndFlush(member("google-1", "other")))
				.hasStackTraceContaining("uq_users_provider_sub");
	}

	@Test
	void rejectsNicknameDifferingOnlyInCase() {
		entityManager.persistAndFlush(member("google-1", "jake.exe"));

		assertThatThrownBy(() -> entityManager.persistAndFlush(member("google-2", "JAKE.exe")))
				.hasStackTraceContaining("uq_user_profiles_nickname");
	}

	@Test
	void rejectsActiveUserWithoutProvider() {
		User user = new User(UserRole.MEMBER, null, null, new Nickname("jake.exe"), SCHEDULE, NOW);

		assertThatThrownBy(() -> entityManager.persistAndFlush(user))
				.hasStackTraceContaining("chk_users_deleted_anonymous");
	}

	@Test
	void removingProfileFromDeletedUserDeletesProfileRow() {
		User user = entityManager.persistAndFlush(member("google-1", "jake.exe"));

		User found = saveAndReload(anonymize(user));

		assertThat(found.getProfile()).isNull();
		assertThat(countProfiles()).isZero();
	}

	@Test
	void removingUserDeletesProfileRow() {
		User user = entityManager.persistAndFlush(member("google-1", "jake.exe"));

		entityManager.remove(user);
		entityManager.flush();

		assertThat(countProfiles()).isZero();
	}

	private long countProfiles() {
		return ((Number) entityManager.getEntityManager().createNativeQuery("SELECT COUNT(*) FROM user_profiles")
				.getSingleResult()).longValue();
	}

	private User saveAndReload(User user) {
		entityManager.persistAndFlush(user);
		entityManager.clear();
		return entityManager.find(User.class, user.getId());
	}

	private static User anonymize(User user) {
		ReflectionTestUtils.setField(user, "provider", null);
		ReflectionTestUtils.setField(user, "sub", null);
		ReflectionTestUtils.setField(user, "profile", null);
		ReflectionTestUtils.setField(user, "deletedAt", NOW);
		return user;
	}

	private static User member(String sub, String nickname) {
		return new User(UserRole.MEMBER, AuthProvider.GOOGLE, sub, new Nickname(nickname), SCHEDULE, NOW);
	}
}
