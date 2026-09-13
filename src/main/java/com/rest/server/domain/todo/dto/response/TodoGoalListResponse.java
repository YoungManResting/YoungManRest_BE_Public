package com.rest.server.domain.todo.dto.response;

import java.util.List;

public record TodoGoalListResponse(List<TodoGoalResponse> goals) {
}
