package com.rest.server.domain.todo.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record TodoOrderRequest(@NotEmpty List<@Valid TodoOrderItemRequest> items) {
}
