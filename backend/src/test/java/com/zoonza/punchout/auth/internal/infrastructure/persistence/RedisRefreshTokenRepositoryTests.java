package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.RefreshToken;
import com.zoonza.punchout.testcontainers.RedisTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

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

	@Test
	void 로그인한_회원의_ID를_찾는다() {
		refreshTokenRepository.save(USER_ID, token, TTL);

		assertThat(refreshTokenRepository.findUserIdByFamilyId(token.getFamilyId())).contains(USER_ID);
		assertThat(refreshTokenRepository.findUserIdByFamilyId(UUID.randomUUID())).isEmpty();
	}

	@Test
	void 지운_로그인은_남아_있는_토큰으로도_되살릴_수_없다() {
		refreshTokenRepository.save(USER_ID, token, TTL);

		refreshTokenRepository.deleteByFamilyId(token.getFamilyId());

		assertThat(refreshTokenRepository.rotate(token, token.rotate(), TTL, Duration.ofSeconds(10))).isFalse();
		assertThat(redisTemplate.hasKey(key)).isFalse();
	}

	@Nested
	@DisplayName("토큰을 교체할 때")
	class Rotate {

		private static final Duration GRACE = Duration.ofSeconds(10);

		private final RefreshToken next = token.rotate();

		@BeforeEach
		void 로그인해_둔다() {
			refreshTokenRepository.save(USER_ID, token, Duration.ofHours(1));
		}

		@Test
		void 지금_유효한_토큰이면_새_토큰으로_바꾸고_만료_시간을_다시_늘린다() {
			assertThat(rotate(token, next)).isTrue();

			assertThat(redisTemplate.opsForHash().entries(key)).isEqualTo(Map.of(
					"userId", USER_ID.toString(), "current", next.hash(), "grace:" + token.hash(), "1"));
			assertThat(redisTemplate.getExpire(key, TimeUnit.SECONDS))
					.isBetween(TTL.minusMinutes(1).toSeconds(), TTL.toSeconds());
		}

		@Test
		void 새_토큰을_받지_못한_채_연달아_새로고침해도_로그인이_유지된다() {
			assertThat(rotate(token, next)).isTrue();
			assertThat(rotate(token, token.rotate())).isTrue();
			assertThat(rotate(token, token.rotate())).isTrue();
			assertThat(rotate(next, token.rotate())).isTrue();
		}

		@Test
		void 유예_시간이_지난_옛_토큰이_오면_도난으로_보고_새_토큰까지_못_쓰게_한다() {
			refreshTokenRepository.rotate(token, next, TTL, Duration.ofMillis(1));
			await().atMost(Duration.ofSeconds(5))
					.until(() -> !redisTemplate.opsForHash().hasKey(key, "grace:" + token.hash()));

			assertThat(rotate(token, token.rotate())).isFalse();
			assertThat(rotate(next, token.rotate())).isFalse();
		}

		@Test
		void 비밀값을_지어낸_토큰이_오면_로그인을_끊는다() {
			assertThat(rotate(token.rotate(), token.rotate())).isFalse();
			assertThat(redisTemplate.hasKey(key)).isFalse();
		}

		@Test
		void 없는_로그인은_되살리지_않는다() {
			RefreshToken unknown = RefreshToken.issue();

			assertThat(rotate(unknown, unknown.rotate())).isFalse();
			assertThat(redisTemplate.hasKey("refresh:" + unknown.getFamilyId())).isFalse();
		}

		private boolean rotate(RefreshToken presented, RefreshToken nextToken) {
			return refreshTokenRepository.rotate(presented, nextToken, TTL, GRACE);
		}
	}
}
