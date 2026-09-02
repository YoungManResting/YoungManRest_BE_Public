package com.rest.server.domain.github.dto.request;

import jakarta.validation.constraints.NotNull;

public record GitHubRepositorySelectionRequest(@NotNull Long repositoryId) {
}
