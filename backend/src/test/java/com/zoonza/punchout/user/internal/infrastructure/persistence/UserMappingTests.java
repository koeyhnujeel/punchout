package com.zoonza.punchout.user.internal.infrastructure.persistence;

import com.zoonza.punchout.testcontainers.MySqlTest;
import com.zoonza.punchout.user.internal.domain.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.DayOfWeek;
import java.util.TimeZone;

import static com.zoonza.punchout.user.internal.fixture.UserFixture.*;
import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.scheduleOn;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@MySqlTest
class UserMappingTests {

	@Autowired
	TestEntityManager entityManager;

	@Test
	void 대소문자만_다른_닉네임은_함께_쓸_수_없다() {
		entityManager.persistAndFlush(member("jake.exe"));

		assertThatThrownBy(() -> entityManager.persistAndFlush(member("JAKE.exe")))
				.hasStackTraceContaining("uq_user_profiles_nickname");
	}

	@Nested
	@DisplayName("회원을 저장하면")
	class WhenSaved {

		@Test
		void 프로필까지_그대로_다시_읽을_수_있다() {
			WorkSchedule schedule = scheduleOn(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY);

			User found = saveAndReload(member("jake.exe", schedule));

			assertThat(found.getRole()).isEqualTo(UserRole.MEMBER);
			assertThat(found.getCreatedAt()).isEqualTo(REGISTERED_AT);
			assertThat(found.getUpdatedAt()).isNotNull();
			assertThat(found.getDeletedAt()).isNull();
			assertThat(found.getProfile().getNickname()).isEqualTo(new Nickname("jake.exe"));
			assertThat(found.getProfile().getCity()).isEqualTo(City.NEW_YORK_NY);
			assertThat(found.getProfile().getIndustry()).isEqualTo(Industry.REAL_ESTATE);
			assertThat(found.getProfile().getWorkSchedule()).isEqualTo(schedule);
			assertThat(found.getProfile().getUpdatedAt()).isNotNull();
		}

		@Test
		void 회원과_프로필의_ID가_시간순으로_정렬되는_UUIDv7로_만들어진다() {
			User saved = entityManager.persistAndFlush(member("jake.exe"));

			assertThat(saved.getId().version()).isEqualTo(7);
			assertThat(saved.getProfile().getId().version()).isEqualTo(7);
		}

		@Test
		void 도시와_업계는_enum_이름이_아니라_정해_둔_코드로_남는다() {
			entityManager.persistAndFlush(member("jake.exe"));

			assertThat(selectOne("SELECT CONCAT_WS('|', city, industry) FROM user_profiles"))
					.isEqualTo("new_york_ny|real_estate");
		}

		@Test
		void 밝히지_않은_도시와_업계는_NULL로_남는다() {
			User found = saveAndReload(memberWithoutCityAndIndustry("jake.exe"));

			assertThat(found.getProfile().getCity()).isNull();
			assertThat(found.getProfile().getIndustry()).isNull();
			assertThat(selectOne("SELECT COUNT(*) FROM user_profiles WHERE city IS NULL AND industry IS NULL"))
					.isEqualTo(1L);
		}

		@Test
		void 근무_요일은_비트마스크로_남는다() {
			entityManager.persistAndFlush(
					member("jake.exe", scheduleOn(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY)));

			assertThat(selectOne("SELECT CAST(workdays AS CHAR) FROM user_profiles")).isEqualTo("69");
		}
	}

	/** JVM 시간대가 UTC인 CI에서도 잘못된 시간대 변환을 잡아내려고 시간대를 바꿔 놓고 확인한다. */
	@Nested
	@DisplayName("서버의 시간대가 UTC가 아니어도")
	class WhenJvmTimeZoneIsNotUtc {

		private final TimeZone original = TimeZone.getDefault();

		@BeforeEach
		void 서버_시간대를_서울로_바꾼다() {
			TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
		}

		@AfterEach
		void 서버_시간대를_되돌린다() {
			TimeZone.setDefault(original);
		}

		@Test
		void 출퇴근_시각은_변환하지_않고_입력한_현지_시각_그대로_남는다() {
			entityManager.persistAndFlush(member("jake.exe"));

			assertThat(selectOne("SELECT CONCAT_WS('|', time_zone, work_start, work_end) FROM user_profiles"))
					.isEqualTo("America/New_York|09:00:00|17:30:00");
		}

		@Test
		void 가입_시각은_UTC로_남는다() {
			entityManager.persistAndFlush(member("jake.exe"));

			assertThat(selectOne("SELECT CAST(created_at AS CHAR) FROM users"))
					.isEqualTo("2026-12-22 22:00:00.123456");
		}
	}

	@Nested
	@DisplayName("회원이 사라질 때")
	class WhenRemoved {

		@Test
		void 탈퇴한_회원은_프로필이_지워지고_익명_행만_남는다() {
			User user = entityManager.persistAndFlush(member("jake.exe"));

			User found = saveAndReload(withdrawn(user));

			assertThat(found.getProfile()).isNull();
			assertThat(found.getDeletedAt()).isNotNull();
			assertThat(countProfiles()).isZero();
		}

		@Test
		void 탈퇴해서_프로필이_없는_회원은_여러_명이어도_된다() {
			entityManager.persistAndFlush(withdrawn(entityManager.persistAndFlush(member("jake.exe"))));
			entityManager.persistAndFlush(withdrawn(entityManager.persistAndFlush(member("dana_k"))));

			assertThat(selectOne("SELECT COUNT(*) FROM users WHERE profile_id IS NULL")).isEqualTo(2L);
		}

		@Test
		void 회원_행을_지우면_프로필도_함께_지워진다() {
			User user = entityManager.persistAndFlush(member("jake.exe"));

			entityManager.remove(user);
			entityManager.flush();

			assertThat(countProfiles()).isZero();
		}
	}

	private User saveAndReload(User user) {
		entityManager.persistAndFlush(user);
		entityManager.clear();
		return entityManager.find(User.class, user.getId());
	}

	private long countProfiles() {
		return (long) selectOne("SELECT COUNT(*) FROM user_profiles");
	}

	private Object selectOne(String sql) {
		return entityManager.getEntityManager().createNativeQuery(sql).getSingleResult();
	}
}
