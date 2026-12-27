package com.zoonza.punchout.user.internal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;


@Embeddable
public record WorkSchedule(
		@Column(name = "time_zone", nullable = false, length = 64)
		ZoneId timeZone,

		@JdbcTypeCode(SqlTypes.LOCAL_TIME)
		@Column(name = "work_start", nullable = false)
		LocalTime start,

		@JdbcTypeCode(SqlTypes.LOCAL_TIME)
		@Column(name = "work_end", nullable = false)
		LocalTime end,

		@Convert(converter = WorkdaysConverter.class)
		@Column(name = "workdays", nullable = false)
		Set<DayOfWeek> workdays) {

	private static final Set<DayOfWeek> WEEKDAYS = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);

	public WorkSchedule {
		Objects.requireNonNull(timeZone, "시간대는 필수입니다");
		Objects.requireNonNull(start, "출근 시각은 필수입니다");
		Objects.requireNonNull(end, "퇴근 시각은 필수입니다");
		Objects.requireNonNull(workdays, "근무 요일은 필수입니다");
		validateTimeZone(timeZone);
		validateWorkTime(start, end);
		validateWorkdays(workdays);
		workdays = Set.copyOf(workdays);
	}

	public static WorkSchedule weekdays(ZoneId timeZone, LocalTime start, LocalTime end) {
		return new WorkSchedule(timeZone, start, end, WEEKDAYS);
	}

	private void validateTimeZone(ZoneId timeZone) {
		// -05:00 같은 고정 시차는 서머타임을 따르지 않아 퇴근 시각이 1시간 틀어진다.
		if (!ZoneId.getAvailableZoneIds().contains(timeZone.getId())) {
			throw new IllegalArgumentException("지역 시간대가 아닙니다: " + timeZone);
		}
	}

	private void validateWorkTime(LocalTime start, LocalTime end) {
		if (start.equals(end)) {
			throw new IllegalArgumentException("출근 시각과 퇴근 시각은 같을 수 없습니다");
		}
	}

	private void validateWorkdays(Set<DayOfWeek> workdays) {
		if (workdays.isEmpty()) {
			throw new IllegalArgumentException("근무 요일은 하루 이상이어야 합니다");
		}
	}
}
