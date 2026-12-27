package com.zoonza.punchout.auth.internal.domain;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    void save(UUID userId, RefreshToken refreshToken, Duration ttl);

    /** 토큰의 비밀값은 확인하지 않는다. 로그인한 회원인지는 {@link #rotate}가 성공해야 알 수 있다. */
    Optional<UUID> findUserIdByFamilyId(UUID familyId);

    /**
     * 받은 토큰이 유효하면 다음 토큰으로 바꾸고 true를 돌려준다.
     * 교체된 지 gracePeriod가 지나지 않은 토큰도 받아 주고, 그보다 오래된 토큰이 오면 도난으로 보고 로그인을 끊는다.
     */
    boolean rotate(RefreshToken presented, RefreshToken next, Duration ttl, Duration gracePeriod);

    void deleteByFamilyId(UUID familyId);
}
