package com.zoonza.punchout;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PunchoutApplication {

	public static void main(String[] args) {
		SpringApplication.run(PunchoutApplication.class, args);
	}

}
