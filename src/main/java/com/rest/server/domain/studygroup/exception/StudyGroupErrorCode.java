package com.rest.server.domain.studygroup.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StudyGroupErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    NOT_FOUND_STUDY_GROUP(HttpStatus.NOT_FOUND, "스터디 그룹을 찾을 수 없습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "스터디 그룹을 수정할 권한이 없습니다."),
    
	NOT_FOUND_USER(HttpStatus.NOT_FOUND, "유저를 찾을 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String message;
	
}
