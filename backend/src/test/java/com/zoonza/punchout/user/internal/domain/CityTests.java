package com.zoonza.punchout.user.internal.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CityTests {

	@Test
	void 모든_도시는_자기_코드로_찾을_수_있다() {
		assertThat(City.values()).allSatisfy(city -> assertThat(City.fromNullable(city.getCode())).isEqualTo(city));
	}

	@Test
	void 코드가_없으면_도시를_밝히지_않은_것으로_본다() {
		assertThat(City.fromNullable(null)).isNull();
	}

	@ParameterizedTest
	@ValueSource(strings = {"atlantis", "NEW_YORK_NY", ""})
	void 목록에_없는_코드는_받지_않는다(String code) {
		assertThatIllegalArgumentException().isThrownBy(() -> City.fromNullable(code))
				.withMessageContaining("Unknown city code: " + code);
	}
}
