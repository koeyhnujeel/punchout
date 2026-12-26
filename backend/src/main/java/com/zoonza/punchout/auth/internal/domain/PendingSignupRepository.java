package com.zoonza.punchout.auth.internal.domain;

import java.time.Duration;
import java.util.Optional;

public interface PendingSignupRepository {
    void save(String signupKey, PendingSignup pendingSignup, Duration ttl);

    Optional<PendingSignup> findBySignupKey(String signupKey);

    void deleteBySignupKey(String signupKey);
}
