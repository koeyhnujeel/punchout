package com.zoonza.punchout.config.web;

import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.common.error.ErrorCode;
import com.zoonza.punchout.common.error.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    ProblemDetail handleBusinessException(BusinessException exception) {
        ErrorCode errorCode = exception.getErrorCode();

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
