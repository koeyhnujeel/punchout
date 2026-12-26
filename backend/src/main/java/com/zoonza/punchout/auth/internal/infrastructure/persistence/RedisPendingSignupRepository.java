package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import com.zoonza.punchout.auth.internal.domain.PendingSignupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RedisPendingSignupRepository implements PendingSignupRepository {
    private final JsonMapper jsonMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    public void save(String signupKey, PendingSignup pendingSignup, Duration ttl) {
        redisTemplate.opsForValue().set(
                getKey(signupKey),
                jsonMapper.writeValueAsString(pendingSignup),
                ttl);
    }

    @Override
    public Optional<PendingSignup> findBySignupKey(String signupKey) {
        String json = redisTemplate.opsForValue().get(getKey(signupKey));

        return Optional.ofNullable(json)
                .map(value -> jsonMapper.readValue(value, PendingSignup.class));
    }

    @Override
    public void deleteBySignupKey(String signupKey) {
        redisTemplate.delete(getKey(signupKey));
    }

    private String getKey(String signupKey) {
        return "signup:" + signupKey;
    }
}
