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
    DUPLICATE_NICKNAME(ErrorType.CONFLICT, "이미 사용 중인 닉네임입니다"),
    ;

    private final ErrorType type;
    private final String message;
}
