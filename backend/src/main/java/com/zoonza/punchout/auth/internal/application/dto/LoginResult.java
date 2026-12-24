package com.zoonza.punchout.auth.internal.application.dto;

public sealed interface LoginResult {
    record LoginCompleted(String refreshToken) implements LoginResult {
    }

    record SignupRequired(String signupKey) implements LoginResult {
    }
}
