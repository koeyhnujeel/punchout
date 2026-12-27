package com.zoonza.punchout.auth.internal.domain;

import java.util.Objects;

public record PendingSignup(AuthProvider provider, String sub) {
    public PendingSignup {
        Objects.requireNonNull(provider, "로그인 제공자는 필수입니다");
        Objects.requireNonNull(sub, "로그인 제공자의 회원 식별자는 필수입니다");
    }
}
