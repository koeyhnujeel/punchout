package com.zoonza.punchout;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

	@Test
	void 모듈은_허용된_모듈의_공개_API에만_의존한다() {
		ApplicationModules.of(PunchoutApplication.class).verify();
	}
}
