package com.zoonza.punchout.common.error;

/** 모듈마다 enum으로 구현한다. enum 상수 이름이 프론트엔드에 전달되는 code가 된다. */
public interface ErrorCode {
    String name();

    ErrorType type();

    String message();
}
