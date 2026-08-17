package com.rest.server.domain.todo.dto.response;

import java.util.List;

public record TodoListResponse(List<TodoItemResponse> todos) {
}
