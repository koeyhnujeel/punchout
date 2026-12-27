package com.zoonza.punchout.user.internal.domain;

import com.zoonza.punchout.common.error.ErrorCode;
import com.zoonza.punchout.common.error.ErrorType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {
    INVALID_USER_INFO(ErrorType.INVALID_INPUT, "회원 정보가 올바르지 않습니다");

    private final ErrorType type;
    private final String message;
}
