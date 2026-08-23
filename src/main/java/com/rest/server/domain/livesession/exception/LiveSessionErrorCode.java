package com.rest.server.domain.livesession.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LiveSessionErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "관리자 권한이 필요합니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "진행 중인 라이브세션이 없습니다."),
    INVALID_SESSION_NAME(HttpStatus.BAD_REQUEST, "주소로 사용할 수 있는 라이브세션 이름을 입력해 주세요."),
    INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "비밀번호가 올바르지 않습니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "라이브세션 입장 권한이 없습니다."),
    BROADCAST_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "라이브 화면 연결을 준비하지 못했습니다."),
    TRANSCRIPTION_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "실시간 음성 전사를 시작하지 못했습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
