package com.zoonza.punchout.config.web;

import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.common.error.ErrorCode;
import com.zoonza.punchout.common.error.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    ProblemDetail handleBusinessException(BusinessException exception) {
        ErrorCode errorCode = exception.getErrorCode();

        // 원인이 있으면 응답의 code만으로는 무엇이 틀렸는지 알 수 없다.
        if (exception.getCause() != null) {
            log.warn("요청을 거절했습니다. code={}", errorCode.name(), exception);
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(toStatus(errorCode.type()), errorCode.message());
        problem.setProperty("code", errorCode.name());

        return problem;
    }

    private HttpStatus toStatus(ErrorType type) {
        return switch (type) {
            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
    }
}
