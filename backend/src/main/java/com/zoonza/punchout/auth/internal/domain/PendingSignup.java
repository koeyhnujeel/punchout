package com.zoonza.punchout.auth.internal.domain;

public record PendingSignup(AuthProvider provider, String sub) {
}
