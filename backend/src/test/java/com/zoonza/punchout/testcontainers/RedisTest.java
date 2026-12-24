package com.zoonza.punchout.testcontainers;

import org.springframework.boot.data.redis.test.autoconfigure.DataRedisTest;
import org.springframework.context.annotation.Import;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 실제 Redis에 저장되는 모습을 확인하는 테스트에 붙인다. 롤백되지 않으므로 테스트마다 다른 키를 써야 한다.
 * <p>
 * 설정이 같아야 스프링 컨텍스트와 컨테이너를 함께 쓸 수 있으므로, 테스트 클래스에 {@code @Import}를 더하지 말고
 * 필요한 객체는 직접 만들어 쓴다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@DataRedisTest
@Import(RedisContainerConfiguration.class)
public @interface RedisTest {
}
