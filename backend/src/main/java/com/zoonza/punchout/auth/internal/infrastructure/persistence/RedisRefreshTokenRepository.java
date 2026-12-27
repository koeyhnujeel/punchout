package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.RefreshToken;
import com.zoonza.punchout.auth.internal.domain.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Repository
@RequiredArgsConstructor
public class RedisRefreshTokenRepository implements RefreshTokenRepository {
    private static final String ROTATED = "ROTATED";
    private static final String REUSED = "REUSED";

    private static final RedisScript<Long> SAVE = RedisScript.of("""
            redis.call('HSET', KEYS[1], 'userId', ARGV[1], 'current', ARGV[2])
            return redis.call('PEXPIRE', KEYS[1], ARGV[3])
            """, Long.class);

    private static final RedisScript<String> ROTATE = RedisScript.of("""
            local current = redis.call('HGET', KEYS[1], 'current')
            if not current then
                return nil
            end

            if current ~= ARGV[1] and redis.call('HEXISTS', KEYS[1], 'grace:' .. ARGV[1]) == 0 then
                redis.call('DEL', KEYS[1])
                return 'REUSED'
            end

            local retired = 'grace:' .. current
            redis.call('HSET', KEYS[1], 'current', ARGV[2], retired, '1')
            redis.call('HPEXPIRE', KEYS[1], ARGV[4], 'FIELDS', 1, retired)
            redis.call('PEXPIRE', KEYS[1], ARGV[3])

            return 'ROTATED'
            """, String.class);

    private final StringRedisTemplate redisTemplate;

    @Override
    public void save(UUID userId, RefreshToken refreshToken, Duration ttl) {
        redisTemplate.execute(SAVE, List.of(getKey(refreshToken.getFamilyId())),
                userId.toString(),
                refreshToken.hash(),
                String.valueOf(ttl.toMillis()));
    }

    @Override
    public Optional<UUID> findUserIdByFamilyId(UUID familyId) {
        return Optional.ofNullable(redisTemplate.<String, String>opsForHash().get(getKey(familyId), "userId"))
                .map(UUID::fromString);
    }

    @Override
    public boolean rotate(
            RefreshToken presented,
            RefreshToken next,
            Duration ttl,
            Duration gracePeriod) {
        String result = redisTemplate.execute(ROTATE, List.of(getKey(presented.getFamilyId())),
                presented.hash(),
                next.hash(),
                String.valueOf(ttl.toMillis()),
                String.valueOf(gracePeriod.toMillis()));

        if (REUSED.equals(result)) {
            log.warn("이미 교체된 리프레시 토큰이 다시 사용되어 로그인을 끊었습니다. familyId={}", presented.getFamilyId());
        }

        return ROTATED.equals(result);
    }

    @Override
    public void deleteByFamilyId(UUID familyId) {
        redisTemplate.delete(getKey(familyId));
    }

    private String getKey(UUID familyId) {
        return "refresh:" + familyId;
    }
}
