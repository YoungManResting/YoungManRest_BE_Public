package com.rest.server.domain.vibecoach.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum VibeCoachErrorCode implements ErrorCode {
    UNAVAILABLE(HttpStatus.BAD_GATEWAY, "AI 에이전트가 응답하지 못했습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus httpStatus;
    private final String message;
}
