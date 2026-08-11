package com.rest.server.domain.github.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GithubErrorCode implements ErrorCode {

    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    GITHUB_APP_INSTALLATION_VERIFICATION_FAILED(HttpStatus.BAD_REQUEST, "GitHub App 설치를 확인하지 못했습니다. 다시 시도해 주세요."),
    NOT_FOUND_GITHUB_USER(HttpStatus.NOT_FOUND,"깃허브 유저를 찾을 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
