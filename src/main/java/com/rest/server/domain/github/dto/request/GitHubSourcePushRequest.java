package com.rest.server.domain.github.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GitHubSourcePushRequest(
        @NotNull Long repositoryId,
        @NotNull @Size(max = 1_000_000) String content,
        @Size(max = 200) String commitMessage) {
}
