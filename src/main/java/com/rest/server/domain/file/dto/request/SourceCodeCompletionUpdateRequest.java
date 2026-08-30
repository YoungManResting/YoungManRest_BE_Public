package com.rest.server.domain.file.dto.request;

import jakarta.validation.constraints.NotNull;

public record SourceCodeCompletionUpdateRequest(@NotNull Boolean completed) {
}
