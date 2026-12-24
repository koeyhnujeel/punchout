package com.zoonza.punchout.auth.internal.domain;

import java.time.Duration;
import java.util.UUID;

public interface RefreshTokenRepository {
    void save(UUID userId, RefreshToken refreshToken, Duration ttl);
}
