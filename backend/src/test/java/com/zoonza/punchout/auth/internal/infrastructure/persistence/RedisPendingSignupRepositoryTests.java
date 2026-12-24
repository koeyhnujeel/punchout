package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import com.zoonza.punchout.testcontainers.RedisTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@RedisTest
class RedisPendingSignupRepositoryTests {

	private static final Duration TTL = Duration.ofMinutes(10);

	@Autowired
	StringRedisTemplate redisTemplate;

	private final String signupKey = UUID.randomUUID().toString();

	@BeforeEach
	void 구글_계정의_가입_대기_정보를_저장한다() {
		new RedisPendingSignupRepository(redisTemplate)
				.save(signupKey, new PendingSignup(AuthProvider.GOOGLE, "google-1"), TTL);
	}

	@Test
	void 가입_키로_제공자_코드와_sub를_찾을_수_있다() {
		assertThat(redisTemplate.opsForHash().entries("signup:" + signupKey))
				.isEqualTo(Map.of("provider", "google", "sub", "google-1"));
	}

	@Test
	void 가입을_마치지_않으면_저절로_지워지도록_만료_시간을_건다() {
		assertThat(redisTemplate.getExpire("signup:" + signupKey, TimeUnit.SECONDS))
				.isBetween(TTL.minusMinutes(1).toSeconds(), TTL.toSeconds());
	}
}
