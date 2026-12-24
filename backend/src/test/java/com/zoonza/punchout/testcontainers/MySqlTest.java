package com.zoonza.punchout.testcontainers;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 실제 MySQL로 JPA 매핑과 쿼리를 확인하는 테스트에 붙인다. 테스트마다 롤백한다.
 * <p>
 * 설정이 같아야 스프링 컨텍스트와 컨테이너를 함께 쓸 수 있으므로, 테스트 클래스에 {@code @Import}를 더하지 말고
 * 필요한 객체는 직접 만들어 쓴다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MySqlContainerConfiguration.class)
public @interface MySqlTest {
}
