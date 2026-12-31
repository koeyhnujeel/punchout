package com.zoonza.punchout.user.internal.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class IndustryTests {

	@Test
	void 모든_업계는_자기_코드로_찾을_수_있다() {
		assertThat(Industry.values()).allSatisfy(industry -> assertThat(Industry.fromNullable(industry.getCode())).isEqualTo(industry));
	}

	@Test
	void 코드가_없으면_업계를_밝히지_않은_것으로_본다() {
		assertThat(Industry.fromNullable(null)).isNull();
	}

	@ParameterizedTest
	@ValueSource(strings = {"piracy", "REAL_ESTATE", ""})
	void 목록에_없는_코드는_받지_않는다(String code) {
		assertThatIllegalArgumentException().isThrownBy(() -> Industry.fromNullable(code))
				.withMessageContaining("Unknown industry code: " + code);
	}
}
