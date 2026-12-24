package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import com.zoonza.punchout.auth.internal.domain.PendingSignupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class RedisPendingSignupRepository implements PendingSignupRepository {
    private final StringRedisTemplate redisTemplate;

    @Override
    public void save(String signupKey, PendingSignup pendingSignup, Duration ttl) {
        String key = getKey(signupKey);

        redisTemplate.opsForHash().putAll(key, Map.of(
                "provider", pendingSignup.provider().getValue(),
                "sub", pendingSignup.sub()));
        redisTemplate.expire(key, ttl);
    }

    private String getKey(String signupKey) {
        return "signup:" + signupKey;
    }
}
