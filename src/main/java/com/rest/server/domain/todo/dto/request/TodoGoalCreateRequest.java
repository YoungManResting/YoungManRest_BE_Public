package com.rest.server.domain.todo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TodoGoalCreateRequest(
        @NotBlank @Size(max = 120) String title,
        @NotNull @Size(max = 1000) String description) {
}
