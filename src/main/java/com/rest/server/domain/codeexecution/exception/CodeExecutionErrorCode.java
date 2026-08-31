package com.rest.server.domain.codeexecution.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CodeExecutionErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "스터디 그룹의 활성 멤버만 코드를 실행할 수 있습니다."),
    CAPACITY_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "채점 서버가 현재 처리 가능한 실행 수에 도달했습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus httpStatus;
    private final String message;
}
