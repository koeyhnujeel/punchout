package com.zoonza.punchout.user.internal.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class WorkdaysConverterTests {

	private final WorkdaysConverter converter = new WorkdaysConverter();

	@ParameterizedTest
	@CsvSource({"MONDAY, 1", "TUESDAY, 2", "WEDNESDAY, 4", "THURSDAY, 8", "FRIDAY, 16", "SATURDAY, 32", "SUNDAY, 64"})
	void 요일마다_정해진_비트로_저장하고_그대로_읽어_온다(DayOfWeek day, byte bit) {
		assertThat(converter.convertToDatabaseColumn(Set.of(day))).isEqualTo(bit);
		assertThat(converter.convertToEntityAttribute(bit)).containsExactly(day);
	}

	@Test
	void 일주일_내내_일해도_1바이트에_담긴다() {
		Set<DayOfWeek> everyDay = EnumSet.allOf(DayOfWeek.class);

		assertThat(converter.convertToDatabaseColumn(everyDay)).isEqualTo((byte) 127);
		assertThat(converter.convertToEntityAttribute((byte) 127)).isEqualTo(everyDay);
	}
}
