package com.rest.server.domain.todo.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.todo.dto.request.TodoCompletionRequest;
import com.rest.server.domain.todo.dto.request.TodoCreateRequest;
import com.rest.server.domain.todo.dto.request.TodoGoalCreateRequest;
import com.rest.server.domain.todo.dto.request.TodoOrderRequest;
import com.rest.server.domain.todo.dto.request.TodoUpdateRequest;
import com.rest.server.domain.todo.dto.response.TodoItemResponse;
import com.rest.server.domain.todo.dto.response.TodoListResponse;
import com.rest.server.domain.todo.dto.response.TodoPageResponse;
import com.rest.server.domain.todo.dto.response.TodoGoalListResponse;
import com.rest.server.domain.todo.dto.response.TodoGoalResponse;
import com.rest.server.domain.todo.exception.TodoErrorCode;
import com.rest.server.domain.todo.service.TodoService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping("/api/todos")
    public TodoListResponse getTodos(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return todoService.getTodos(requireUserId(principal), date);
    }

    @GetMapping("/api/todo-goals")
    public TodoGoalListResponse getGoals(@AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return todoService.getGoals(requireUserId(principal));
    }

    @GetMapping("/api/todos/history")
    public TodoPageResponse getTodoHistory(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return todoService.getTodoHistory(
                requireUserId(principal), Math.max(page, 0), Math.min(Math.max(size, 1), 100));
    }

    @PostMapping("/api/todos")
    public ResponseEntity<TodoItemResponse> createTodo(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid TodoCreateRequest request) {
        TodoItemResponse response = todoService.createTodo(
                requireUserId(principal),
                request.title(),
                request.description(),
                request.date(),
                request.dueDate());
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/api/todo-goals")
    public ResponseEntity<TodoGoalResponse> createGoal(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid TodoGoalCreateRequest request) {
        TodoGoalResponse response = todoService.createGoal(
                requireUserId(principal), request.title(), request.description());
        return ResponseEntity.status(201).body(response);
    }

    @PatchMapping("/api/todos/{todoId}")
    public TodoItemResponse updateTodo(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long todoId,
            @RequestBody @Valid TodoUpdateRequest request) {
        return todoService.updateTodo(
                requireUserId(principal),
                todoId,
                request.title(),
                request.description(),
                request.date(),
                request.dueDate());
    }

    @PatchMapping("/api/todos/{todoId}/completion")
    public TodoItemResponse updateCompletion(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long todoId,
            @RequestBody @Valid TodoCompletionRequest request) {
        return todoService.updateCompletion(requireUserId(principal), todoId, request.completed());
    }

    @PatchMapping("/api/todo-goals/{goalId}/completion")
    public TodoGoalResponse updateGoalCompletion(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long goalId,
            @RequestBody @Valid TodoCompletionRequest request) {
        return todoService.updateGoalCompletion(requireUserId(principal), goalId, request.completed());
    }

    @DeleteMapping("/api/todos/{todoId}")
    public ResponseEntity<Void> deleteTodo(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long todoId) {
        todoService.deleteTodo(requireUserId(principal), todoId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/todos/order")
    public ResponseEntity<Void> updateOrder(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid TodoOrderRequest request) {
        todoService.updateOrder(requireUserId(principal), request.items());
        return ResponseEntity.noContent().build();
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(TodoErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
