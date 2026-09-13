package com.rest.server.domain.todo.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TodoOrderItemRequest(
        @NotNull Long todoId,
        @NotNull LocalDate date,
        @NotNull @Min(0) Integer position) {
}
