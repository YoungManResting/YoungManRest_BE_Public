package com.rest.server.domain.studygroup.workspace.dto.request;

import jakarta.validation.constraints.NotNull;

public record SourceCodeCompletionUpdateRequest(@NotNull Boolean completed) {
}
