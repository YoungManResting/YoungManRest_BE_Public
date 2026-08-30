package com.rest.server.domain.community.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CommunityErrorCode implements ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인 후 게시글을 작성할 수 있습니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "댓글을 수정하거나 삭제할 권한이 없습니다."),
    NOT_FOUND_BOARD(HttpStatus.NOT_FOUND, "게시판을 찾을 수 없습니다."),
    NOT_FOUND_POST(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."),
    NOT_FOUND_COMMENT(HttpStatus.NOT_FOUND, "댓글을 찾을 수 없습니다."),
    INVALID_COMMENT_PARENT(HttpStatus.BAD_REQUEST, "답글은 원댓글에만 작성할 수 있습니다."),
    EMPTY_CONTENT(HttpStatus.BAD_REQUEST, "본문을 입력해 주세요."),
    INVALID_ATTACHMENT(HttpStatus.BAD_REQUEST, "첨부 이미지를 확인할 수 없습니다."),
    INVALID_IMAGE(HttpStatus.BAD_REQUEST, "이미지 파일만 첨부할 수 있습니다."),
    IMAGE_TOO_LARGE(HttpStatus.BAD_REQUEST, "이미지는 10MB 이하만 첨부할 수 있습니다."),
    STORAGE_NOT_CONFIGURED(HttpStatus.INTERNAL_SERVER_ERROR, "이미지 저장소가 설정되지 않았습니다."),
    SEO_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "게시글 SEO 생성에 실패했습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
