package com.rest.server.domain.scheduleagent.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ScheduleAgentErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "스터디 그룹의 활성 멤버만 이용할 수 있습니다."),
    INVALID_WEEK(HttpStatus.BAD_REQUEST, "이번 주 일정 범위가 올바르지 않습니다."),
    UNAVAILABLE(HttpStatus.BAD_GATEWAY, "AI 에이전트가 응답하지 못했습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus httpStatus;
    private final String message;
}
