package com.rest.server.domain.todo.dto.response;

import java.util.List;

import org.springframework.data.domain.Page;

public record TodoPageResponse(
        List<TodoItemResponse> todos,
        int page,
        int totalPages,
        long totalElements) {

    public static TodoPageResponse from(Page<TodoItemResponse> page) {
        return new TodoPageResponse(
                page.getContent(),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements());
    }
}
