package com.zoonza.punchout.user.internal.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.Set;

import static com.zoonza.punchout.user.internal.fixture.WorkScheduleFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class WorkScheduleTests {

	private static final Set<DayOfWeek> MONDAY = Set.of(DayOfWeek.MONDAY);

	@Test
	void 평일_근무_일정은_월요일부터_금요일까지다() {
		WorkSchedule schedule = WorkSchedule.weekdays(NEW_YORK, WORK_START, WORK_END);

		assertThat(schedule.workdays()).containsExactlyInAnyOrder(DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
				DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
		assertThat(schedule.timeZone()).isEqualTo(NEW_YORK);
		assertThat(schedule.start()).isEqualTo(WORK_START);
		assertThat(schedule.end()).isEqualTo(WORK_END);
	}

	@Test
	void 다음_날_새벽에_퇴근하는_야간_근무도_만들_수_있다() {
		WorkSchedule schedule = new WorkSchedule(NEW_YORK, LocalTime.of(22, 0), LocalTime.of(6, 0), MONDAY);

		assertThat(schedule.end()).isBefore(schedule.start());
	}

	@Test
	void 만들_때_넘긴_요일_목록을_나중에_바꿔도_근무_일정은_그대로다() {
		Set<DayOfWeek> workdays = EnumSet.of(DayOfWeek.MONDAY);
		WorkSchedule schedule = new WorkSchedule(NEW_YORK, WORK_START, WORK_END, workdays);

		workdays.add(DayOfWeek.SUNDAY);

		assertThat(schedule.workdays()).containsExactly(DayOfWeek.MONDAY);
	}

	@Test
	void 필수_값이_하나라도_없으면_우리_버그로_본다() {
		assertThatNullPointerException().isThrownBy(() -> new WorkSchedule(null, WORK_START, WORK_END, MONDAY))
				.withMessageContaining("시간대");
		assertThatNullPointerException().isThrownBy(() -> new WorkSchedule(NEW_YORK, null, WORK_END, MONDAY))
				.withMessageContaining("출근 시각");
		assertThatNullPointerException().isThrownBy(() -> new WorkSchedule(NEW_YORK, WORK_START, null, MONDAY))
				.withMessageContaining("퇴근 시각");
		assertThatNullPointerException().isThrownBy(() -> new WorkSchedule(NEW_YORK, WORK_START, WORK_END, null))
				.withMessageContaining("근무 요일");
	}

	@ParameterizedTest
	@ValueSource(strings = {"-05:00", "UTC-05:00", "GMT-5", "Z"})
	void 서머타임을_따르지_않는_고정_시차로는_만들_수_없다(String timeZone) {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> new WorkSchedule(ZoneId.of(timeZone), WORK_START, WORK_END, MONDAY))
				.withMessageContaining("지역 시간대");
	}

	/** 브라우저가 알려 주는 시간대에는 옛 이름이나 서머타임이 없는 지역도 있다. */
	@ParameterizedTest
	@ValueSource(strings = {"America/Phoenix", "Pacific/Honolulu", "America/Detroit", "US/Eastern"})
	void 지역_이름으로_된_시간대는_모두_받는다(String timeZone) {
		assertThat(new WorkSchedule(ZoneId.of(timeZone), WORK_START, WORK_END, MONDAY).timeZone())
				.isEqualTo(ZoneId.of(timeZone));
	}

	@Test
	void 출근_시각과_퇴근_시각이_같으면_만들_수_없다() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> new WorkSchedule(NEW_YORK, WORK_START, WORK_START, MONDAY))
				.withMessageContaining("같을 수 없습니다");
	}

	@Test
	void 근무_요일이_하루도_없으면_만들_수_없다() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> new WorkSchedule(NEW_YORK, WORK_START, WORK_END, Set.of()))
				.withMessageContaining("근무 요일");
	}
}
