package com.zoonza.punchout.testcontainers;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@TestConfiguration(proxyBeanMethods = false)
@Import({MySqlContainerConfiguration.class, RedisContainerConfiguration.class})
public class TestcontainersConfiguration {
}
