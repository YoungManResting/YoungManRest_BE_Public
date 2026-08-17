package com.rest.server.domain.todo.dto.response;

import java.time.LocalDate;

import com.rest.server.domain.todo.entity.TodoItem;

public record TodoItemResponse(
        Long todoId,
        String title,
        String description,
        LocalDate date,
        LocalDate dueDate,
        boolean completed,
        int position) {

    public static TodoItemResponse from(TodoItem item) {
        return new TodoItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getPlanDate(),
                item.getDueDate(),
                item.isCompleted(),
                item.getPosition());
    }
}
