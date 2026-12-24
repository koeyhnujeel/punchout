package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.RefreshToken;
import com.zoonza.punchout.auth.internal.domain.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;


@Repository
@RequiredArgsConstructor
public class RedisRefreshTokenRepository implements RefreshTokenRepository {
    private final StringRedisTemplate redisTemplate;

    @Override
    public void save(UUID userId, RefreshToken refreshToken, Duration ttl) {
        String key = getKey(refreshToken.getFamilyId());

        redisTemplate.opsForHash().putAll(key, Map.of(
                "userId", userId.toString(),
                "current", refreshToken.hash()));
        redisTemplate.expire(key, ttl);
    }

    private String getKey(UUID familyId) {
        return "refresh:" + familyId;
    }
}
