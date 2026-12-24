package com.zoonza.punchout.auth.internal.domain;

import java.time.Duration;

public interface PendingSignupRepository {
    void save(String signupKey, PendingSignup pendingSignup, Duration ttl);
}
