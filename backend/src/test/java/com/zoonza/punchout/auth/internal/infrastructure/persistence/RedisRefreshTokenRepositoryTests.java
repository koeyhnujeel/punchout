package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.RefreshToken;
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
class RedisRefreshTokenRepositoryTests {

	private static final UUID USER_ID = UUID.randomUUID();
	private static final Duration TTL = Duration.ofDays(14);

	@Autowired
	StringRedisTemplate redisTemplate;

	RedisRefreshTokenRepository refreshTokenRepository;

	private final RefreshToken token = RefreshToken.issue();
	private final String key = "refresh:" + token.getFamilyId();

	@BeforeEach
	void 저장소를_준비한다() {
		refreshTokenRepository = new RedisRefreshTokenRepository(redisTemplate);
	}

	@Test
	void 토큰_계열마다_회원_ID와_현재_토큰의_해시를_저장한다() {
		refreshTokenRepository.save(USER_ID, token, TTL);

		assertThat(redisTemplate.opsForHash().entries(key))
				.isEqualTo(Map.of("userId", USER_ID.toString(), "current", token.hash()));
	}

	@Test
	void 토큰의_비밀값은_키에도_값에도_남기지_않는다() {
		refreshTokenRepository.save(USER_ID, token, TTL);

		assertThat(redisTemplate.keys("*")).noneMatch(saved -> saved.contains(token.getSecret()));
		assertThat(redisTemplate.opsForHash().values(key)).isNotEmpty()
				.noneMatch(saved -> saved.toString().contains(token.getSecret()));
	}

	@Test
	void 유효_기간이_지나면_저절로_지워지도록_만료_시간을_건다() {
		refreshTokenRepository.save(USER_ID, token, TTL);

		assertThat(redisTemplate.getExpire(key, TimeUnit.SECONDS))
				.isBetween(TTL.minusMinutes(1).toSeconds(), TTL.toSeconds());
	}

	@Test
	void 교체한_토큰을_저장하면_같은_계열의_해시가_바뀌고_만료_시간도_다시_늘어난다() {
		refreshTokenRepository.save(USER_ID, token, Duration.ofHours(1));
		RefreshToken rotated = token.rotate();

		refreshTokenRepository.save(USER_ID, rotated, TTL);

		assertThat(redisTemplate.opsForHash().get(key, "current")).isEqualTo(rotated.hash());
		assertThat(redisTemplate.getExpire(key, TimeUnit.SECONDS)).isGreaterThan(Duration.ofHours(1).toSeconds());
	}
}
