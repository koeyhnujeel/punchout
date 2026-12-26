package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import com.zoonza.punchout.testcontainers.RedisTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@RedisTest
class RedisPendingSignupRepositoryTests {

	private static final Duration TTL = Duration.ofMinutes(10);

	@Autowired
	StringRedisTemplate redisTemplate;

	private final String signupKey = UUID.randomUUID().toString();
	private final PendingSignup pendingSignup = new PendingSignup(AuthProvider.GOOGLE, "google-1");

	private RedisPendingSignupRepository repository;

	@BeforeEach
	void 구글_계정의_가입_대기_정보를_저장한다() {
		repository = new RedisPendingSignupRepository(JsonMapper.builder().build(), redisTemplate);
		repository.save(signupKey, pendingSignup, TTL);
	}

	@Test
	void 가입_키로_저장한_가입_대기_정보를_찾는다() {
		assertThat(repository.findBySignupKey(signupKey)).contains(pendingSignup);
	}

	@Test
	void 만료됐거나_모르는_가입_키로는_아무것도_찾지_못한다() {
		assertThat(repository.findBySignupKey(UUID.randomUUID().toString())).isEmpty();
	}

	@Test
	void 삭제한_가입_키는_다시_쓸_수_없다() {
		repository.deleteBySignupKey(signupKey);

		assertThat(repository.findBySignupKey(signupKey)).isEmpty();
	}

	@Test
	void 가입을_마치지_않으면_저절로_지워지도록_만료_시간을_건다() {
		assertThat(redisTemplate.getExpire("signup:" + signupKey, TimeUnit.SECONDS))
				.isBetween(TTL.minusMinutes(1).toSeconds(), TTL.toSeconds());
	}
}
