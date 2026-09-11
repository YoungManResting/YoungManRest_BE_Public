package com.rest.server.domain.whatis.exception;

import org.springframework.http.HttpStatus;
import com.rest.server.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WhatIsErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."),
    ALREADY_STARTED(HttpStatus.CONFLICT, "이미 생성 중이거나 발행된 게시글입니다.");
    private final HttpStatus httpStatus;
    private final String message;
}
