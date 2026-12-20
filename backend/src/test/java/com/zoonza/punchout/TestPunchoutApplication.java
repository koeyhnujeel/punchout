package com.zoonza.punchout;

import com.zoonza.punchout.testcontainers.TestcontainersConfiguration;
import org.springframework.boot.SpringApplication;

public class TestPunchoutApplication {

	public static void main(String[] args) {
		SpringApplication.from(PunchoutApplication::main).with(TestcontainersConfiguration.class).run(args);
	}
}
