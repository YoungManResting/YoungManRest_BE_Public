package com.rest.server.domain.github.exception;

import org.springframework.http.HttpStatus;

import com.rest.server.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GithubErrorCode implements ErrorCode {

    GITHUB_APP_ALREADY_CONNECTED(HttpStatus.CONFLICT, "이미 GitHub App이 연결되어 있습니다. 재연결하려면 먼저 완전 해제해 주세요."),

    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    GITHUB_APP_NOT_CONFIGURED(HttpStatus.SERVICE_UNAVAILABLE, "GitHub App 설정이 완료되지 않았습니다."),
    GITHUB_APP_INSTALLATION_VERIFICATION_FAILED(HttpStatus.BAD_REQUEST, "GitHub App 설치를 확인하지 못했습니다. 다시 시도해 주세요."),
    GITHUB_APP_INSTALLATION_CONFLICT(HttpStatus.CONFLICT, "이미 다른 계정에 연결된 GitHub App 설치입니다."),
    GITHUB_REPOSITORY_SELECTION_REQUIRED(HttpStatus.BAD_REQUEST, "GitHub App 설치 화면에서 저장소를 하나만 선택해 주세요."),
    GITHUB_REPOSITORY_NOT_FOUND(HttpStatus.NOT_FOUND, "선택한 GitHub 저장소를 찾을 수 없습니다."),
    GITHUB_REPOSITORY_NOT_CONNECTED(HttpStatus.BAD_REQUEST, "연결된 GitHub 저장소가 없습니다."),
    GITHUB_API_FAILED(HttpStatus.BAD_GATEWAY, "GitHub API 요청에 실패했습니다."),
    NOT_FOUND_GITHUB_USER(HttpStatus.NOT_FOUND, "연결된 GitHub 계정을 찾을 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
