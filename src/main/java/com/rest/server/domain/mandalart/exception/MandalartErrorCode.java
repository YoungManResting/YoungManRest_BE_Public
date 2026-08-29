package com.rest.server.domain.mandalart.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MandalartErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    INVALID_CELLS(HttpStatus.BAD_REQUEST, "만다라트의 모든 칸을 올바르게 입력해 주세요.");

    private final HttpStatus httpStatus;
    private final String message;
}
