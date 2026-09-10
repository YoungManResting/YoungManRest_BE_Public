package com.rest.server.domain.aicompetency.exception;

import org.springframework.http.HttpStatus;
import com.rest.server.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AiCompetencyErrorCode implements ErrorCode {
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "올바르지 않은 요청입니다."),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "사용자 정보를 다시 확인해 주세요."),
    CHAT_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "채팅은 3초에 한 번 보낼 수 있습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}

