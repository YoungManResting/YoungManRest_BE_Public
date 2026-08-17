package com.rest.server.domain.form.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FormErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "관리자 권한이 필요합니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "폼을 찾을 수 없습니다."),
    SLUG_DUPLICATE(HttpStatus.CONFLICT, "이미 사용 중인 주소입니다."),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "잠시 후 다시 시도해 주세요.");

    private final HttpStatus httpStatus;
    private final String message;
}
