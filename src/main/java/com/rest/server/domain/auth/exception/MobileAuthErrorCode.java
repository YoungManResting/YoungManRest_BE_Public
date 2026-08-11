package com.rest.server.domain.auth.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MobileAuthErrorCode implements ErrorCode {

    INVALID_MOBILE_AUTH_REQUEST(HttpStatus.BAD_REQUEST, "모바일 로그인 요청이 올바르지 않습니다."),
    INVALID_MOBILE_AUTH_CODE(HttpStatus.UNAUTHORIZED, "모바일 로그인 요청이 만료되었거나 올바르지 않습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
