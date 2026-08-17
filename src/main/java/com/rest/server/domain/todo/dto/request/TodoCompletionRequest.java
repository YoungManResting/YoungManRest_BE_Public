package com.rest.server.domain.todo.dto.request;

import jakarta.validation.constraints.NotNull;

public record TodoCompletionRequest(@NotNull Boolean completed) {
}
