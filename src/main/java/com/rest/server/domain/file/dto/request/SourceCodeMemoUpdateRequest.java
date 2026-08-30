package com.rest.server.domain.file.dto.request;

import jakarta.validation.constraints.NotNull;

public record SourceCodeMemoUpdateRequest(
        boolean completed,
        @NotNull String timeComplexity,
        @NotNull String spaceComplexity,
        @NotNull String approach,
        @NotNull String keyIdea) {
}
