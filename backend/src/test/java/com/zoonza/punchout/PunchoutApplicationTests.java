package com.zoonza.punchout;

import com.zoonza.punchout.testcontainers.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class PunchoutApplicationTests {

	@Test
	void contextLoads() {
	}

}
