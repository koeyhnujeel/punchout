package com.zoonza.punchout.account.internal.domain;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class WorkScheduleTests {

	private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");
	private static final LocalTime NINE = LocalTime.of(9, 0);
	private static final LocalTime FIVE_PM = LocalTime.of(17, 0);
	private static final Set<DayOfWeek> MONDAY = Set.of(DayOfWeek.MONDAY);

	@Test
	void allowsOvernightShift() {
		WorkSchedule schedule = new WorkSchedule(NEW_YORK, LocalTime.of(22, 0), LocalTime.of(6, 0), MONDAY);

		assertThat(schedule.end()).isBefore(schedule.start());
	}

	@Test
	void rejectsMissingTimeZone() {
		assertThatIllegalArgumentException().isThrownBy(() -> new WorkSchedule(null, NINE, FIVE_PM, MONDAY))
				.withMessageContaining("시간대");
	}

	@Test
	void rejectsMissingOrSameWorkTime() {
		assertThatIllegalArgumentException().isThrownBy(() -> new WorkSchedule(NEW_YORK, null, FIVE_PM, MONDAY))
				.withMessageContaining("비어 있을 수 없습니다");
		assertThatIllegalArgumentException().isThrownBy(() -> new WorkSchedule(NEW_YORK, NINE, NINE, MONDAY))
				.withMessageContaining("같을 수 없습니다");
	}

	@Test
	void rejectsMissingOrEmptyWorkdays() {
		assertThatIllegalArgumentException().isThrownBy(() -> new WorkSchedule(NEW_YORK, NINE, FIVE_PM, null))
				.withMessageContaining("근무 요일");
		assertThatIllegalArgumentException().isThrownBy(() -> new WorkSchedule(NEW_YORK, NINE, FIVE_PM, Set.of()))
				.withMessageContaining("근무 요일");
	}
}
