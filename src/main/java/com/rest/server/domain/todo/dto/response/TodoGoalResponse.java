package com.rest.server.domain.todo.dto.response;

import com.rest.server.domain.todo.entity.TodoGoal;

public record TodoGoalResponse(
        Long goalId,
        String title,
        String description,
        boolean completed) {

    public static TodoGoalResponse from(TodoGoal goal) {
        return new TodoGoalResponse(goal.getId(), goal.getTitle(), goal.getDescription(), goal.isCompleted());
    }
}
