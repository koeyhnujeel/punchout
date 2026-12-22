package com.zoonza.punchout.account.internal.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.Set;

/** 월=1, 화=2, 수=4 ... 일=64의 합으로 저장한다. */
@Converter
class WorkdaysConverter implements AttributeConverter<Set<DayOfWeek>, Byte> {

	@Override
	public Byte convertToDatabaseColumn(Set<DayOfWeek> workdays) {
		if (workdays == null) {
			return null;
		}
		int mask = 0;
		for (DayOfWeek day : workdays) {
			mask |= 1 << day.ordinal();
		}
		return (byte) mask;
	}

	@Override
	public Set<DayOfWeek> convertToEntityAttribute(Byte mask) {
		if (mask == null) {
			return null;
		}
		Set<DayOfWeek> workdays = EnumSet.noneOf(DayOfWeek.class);
		for (DayOfWeek day : DayOfWeek.values()) {
			if ((mask & 1 << day.ordinal()) != 0) {
				workdays.add(day);
			}
		}
		return workdays;
	}
}
