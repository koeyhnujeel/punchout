package com.zoonza.punchout.user.internal.fixture;

import com.zoonza.punchout.user.internal.domain.WorkSchedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;

public final class WorkScheduleFixture {

	public static final ZoneId NEW_YORK = ZoneId.of("America/New_York");
	public static final LocalTime WORK_START = LocalTime.of(9, 0);
	public static final LocalTime WORK_END = LocalTime.of(17, 30);

	private WorkScheduleFixture() {
	}

	/** 뉴욕에서 평일 9시부터 5시 반까지 일하는 근무 일정 */
	public static WorkSchedule weekdaySchedule() {
		return scheduleOn(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
				DayOfWeek.FRIDAY);
	}

	public static WorkSchedule scheduleOn(DayOfWeek... workdays) {
		return new WorkSchedule(NEW_YORK, WORK_START, WORK_END, Set.of(workdays));
	}
}
