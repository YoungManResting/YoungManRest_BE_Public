package com.rest.server.domain.user.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {
    NOT_FOUND_USER(HttpStatus.NOT_FOUND, "유저를 찾을 수 없습니다."),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "이미 사용 중인 닉네임입니다."),
    NICKNAME_CHANGE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "닉네임은 하루에 한 번만 변경할 수 있습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
