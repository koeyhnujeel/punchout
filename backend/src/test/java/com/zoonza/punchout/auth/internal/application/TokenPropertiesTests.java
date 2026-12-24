package com.zoonza.punchout.auth.internal.application;

import org.junit.jupiter.api.Test;

import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.SECRET_KEY;
import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.tokenProperties;
import static org.assertj.core.api.Assertions.assertThat;

class TokenPropertiesTests {

	@Test
	void 로그에_찍혀도_서명_비밀키는_드러나지_않는다() {
		assertThat(tokenProperties().toString()).doesNotContain(SECRET_KEY);
	}
}
