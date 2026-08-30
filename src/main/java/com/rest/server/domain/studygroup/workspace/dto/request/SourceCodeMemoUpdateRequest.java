package com.rest.server.domain.studygroup.workspace.dto.request;

import jakarta.validation.constraints.NotNull;

public record SourceCodeMemoUpdateRequest(
        @NotNull String timeComplexity,
        @NotNull String spaceComplexity,
        @NotNull String approach,
        @NotNull String keyIdea) {
}
