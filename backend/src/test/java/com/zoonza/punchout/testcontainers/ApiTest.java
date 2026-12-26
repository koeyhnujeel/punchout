package com.zoonza.punchout.testcontainers;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 보안 설정부터 MySQL과 Redis까지 실제로 이어서 확인하는 테스트에 붙인다. 롤백되지 않으므로 테스트마다 다른 값을 써야 한다.
 * <p>
 * 설정이 같아야 스프링 컨텍스트와 컨테이너를 함께 쓸 수 있으므로, 테스트 클래스에 설정을 더하지 않는다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public @interface ApiTest {
}
