package com.rest.server.domain.github.dto.response;

public record GitHubSourcePushResponse(
        String path,
        String memoPath,
        String repositoryUrl,
        String commitUrl) {
}
