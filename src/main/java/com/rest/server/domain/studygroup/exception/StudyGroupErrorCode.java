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
    NOT_FOUND_DOCUMENT(HttpStatus.NOT_FOUND, "스터디 문서를 찾을 수 없습니다."),
    NOT_FOUND_SOURCE_CODE(HttpStatus.NOT_FOUND, "소스 코드를 찾을 수 없습니다."),
    SOURCE_CODE_ANALYSIS_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "AI 코드 분석을 완료하지 못했습니다. 잠시 후 다시 시도해주세요."),
    SOURCE_CODE_ANALYSIS_DAILY_LIMIT(HttpStatus.TOO_MANY_REQUESTS, "코드 시각화는 하루에 30번까지 사용할 수 있습니다."),
    NOT_FOUND_SOURCE_CODE_COMMENT(HttpStatus.NOT_FOUND, "소스 코드 메시지를 찾을 수 없습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "스터디 그룹을 수정할 권한이 없습니다."),
    CANNOT_LEAVE_STUDY_GROUP(HttpStatus.BAD_REQUEST, "다른 멤버가 없어 스터디를 나갈 수 없습니다. 스터디 그룹을 삭제해 주세요."),
    INVALID_OWNER_TRANSFER(HttpStatus.BAD_REQUEST, "위임할 스터디 멤버를 선택해 주세요."),
    NOT_FOUND_INVITATION(HttpStatus.NOT_FOUND, "초대를 찾을 수 없습니다."),
    INVALID_INVITATION(HttpStatus.BAD_REQUEST, "초대할 수 없는 유저입니다."),
    INVITATION_REJECTED_TODAY(HttpStatus.CONFLICT, "오늘 거절한 스터디 초대는 다시 보낼 수 없습니다."),
    NOT_FOUND_JOIN_REQUEST(HttpStatus.NOT_FOUND, "가입 요청을 찾을 수 없습니다."),
    JOIN_REQUEST_ALREADY_PENDING(HttpStatus.CONFLICT, "이미 가입 승인을 기다리고 있습니다."),
    PENDING_JOIN_REQUEST_EXISTS(HttpStatus.CONFLICT, "가입 요청을 보낸 사용자입니다. 가입 요청을 승인해 주세요."),
    PENDING_INVITATION_EXISTS(HttpStatus.CONFLICT, "이 스터디에서 받은 초대가 있습니다. 초대에 응답해 주세요."),
    ALREADY_STUDY_GROUP_MEMBER(HttpStatus.CONFLICT, "이미 가입한 스터디입니다."),
    STUDY_GROUP_MEMBER_LIMIT_REACHED(HttpStatus.CONFLICT, "스터디 그룹은 최대 10명까지 가입할 수 있습니다."),
    CANNOT_JOIN_PRIVATE_STUDY_GROUP(HttpStatus.FORBIDDEN, "비공개 스터디에는 가입을 요청할 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
