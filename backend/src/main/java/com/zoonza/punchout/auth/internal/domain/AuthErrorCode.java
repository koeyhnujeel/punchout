package com.zoonza.punchout.auth.internal.domain;

import com.zoonza.punchout.common.error.ErrorCode;
import com.zoonza.punchout.common.error.ErrorType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {
    SIGNUP_EXPIRED(ErrorType.UNAUTHORIZED, "가입 대기 정보가 없거나 만료되었습니다"),
    ALREADY_SIGNED_UP(ErrorType.CONFLICT, "이미 가입한 계정입니다"),
    SESSION_EXPIRED(ErrorType.UNAUTHORIZED, "로그인 세션이 없거나 만료되었습니다");

    private final ErrorType type;
    private final String message;
}
