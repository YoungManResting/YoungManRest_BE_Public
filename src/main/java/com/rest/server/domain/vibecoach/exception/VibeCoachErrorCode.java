package com.rest.server.domain.vibecoach.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum VibeCoachErrorCode implements ErrorCode {
    PROBLEM_NOT_FOUND(HttpStatus.NOT_FOUND, "바이브코치 문제를 찾을 수 없습니다."),
    CONVERSATION_NOT_FOUND(HttpStatus.NOT_FOUND, "풀이 기록을 찾을 수 없습니다."),
    CONVERSATION_FORBIDDEN(HttpStatus.FORBIDDEN, "이 풀이 기록에 접근할 수 없습니다."),
    CONVERSATION_PROBLEM_MISMATCH(HttpStatus.BAD_REQUEST, "선택한 문제와 풀이 기록이 일치하지 않습니다."),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "요청 횟수를 초과했습니다. 잠시 후 다시 시도해 주세요."),
    UNAVAILABLE(HttpStatus.BAD_GATEWAY, "AI 에이전트가 응답하지 못했습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus httpStatus;
    private final String message;
}
