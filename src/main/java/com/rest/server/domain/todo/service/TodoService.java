package com.rest.server.domain.todo.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import com.rest.server.domain.todo.dto.request.TodoOrderItemRequest;
import com.rest.server.domain.todo.dto.response.TodoItemResponse;
import com.rest.server.domain.todo.dto.response.TodoListResponse;
import com.rest.server.domain.todo.dto.response.TodoPageResponse;
import com.rest.server.domain.todo.dto.response.TodoGoalListResponse;
import com.rest.server.domain.todo.dto.response.TodoGoalResponse;
import com.rest.server.domain.todo.entity.TodoGoal;
import com.rest.server.domain.todo.entity.TodoItem;
import com.rest.server.domain.todo.exception.TodoErrorCode;
import com.rest.server.domain.todo.repository.TodoItemRepository;
import com.rest.server.domain.todo.repository.TodoGoalRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final UserRepository userRepository;
    private final TodoItemRepository todoItemRepository;
    private final TodoGoalRepository todoGoalRepository;

    @Transactional(readOnly = true)
    public TodoListResponse getTodos(Long userId, LocalDate date) {
        List<TodoItem> items = date == null
                ? todoItemRepository.findByUserIdAndDeletedAtIsNullOrderByPlanDateAscPositionAscIdAsc(userId)
                : todoItemRepository.findByUserIdAndPlanDateAndDeletedAtIsNullOrderByPositionAscIdAsc(userId, date);
        return new TodoListResponse(items.stream().map(TodoItemResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public TodoGoalListResponse getGoals(Long userId) {
        return new TodoGoalListResponse(todoGoalRepository
                .findByUserIdAndDeletedAtIsNullOrderByCompletedAscCreatedAtDescIdDesc(userId)
                .stream()
                .map(TodoGoalResponse::from)
                .toList());
    }

    @Transactional
    public TodoItemResponse createTodo(
            Long userId,
            String title,
            String description,
            LocalDate date,
            LocalDate dueDate) {
        validateDueDate(date, dueDate);
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
        int position = findMaxPosition(userId, date) + 1;
        TodoItem item = todoItemRepository.save(TodoItem.create(
                user,
                title.trim(),
                description.trim(),
                date,
                dueDate,
                position));
        return TodoItemResponse.from(item);
    }

    @Transactional
    public TodoGoalResponse createGoal(Long userId, String title, String description) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
        TodoGoal goal = todoGoalRepository.save(TodoGoal.create(user, title.trim(), description.trim()));
        return TodoGoalResponse.from(goal);
    }

    @Transactional
    public TodoItemResponse updateTodo(
            Long userId,
            Long todoId,
            String title,
            String description,
            LocalDate date,
            LocalDate dueDate) {
        validateDueDate(date, dueDate);
        TodoItem item = getOwnedTodo(userId, todoId);
        int position = Objects.equals(item.getPlanDate(), date)
                ? item.getPosition()
                : findMaxPosition(userId, date) + 1;
        item.update(title.trim(), description.trim(), date, dueDate, position);
        return TodoItemResponse.from(item);
    }

    @Transactional
    public TodoItemResponse updateCompletion(Long userId, Long todoId, boolean completed) {
        TodoItem item = getOwnedTodo(userId, todoId);
        item.setCompleted(completed);
        return TodoItemResponse.from(item);
    }

    @Transactional
    public TodoGoalResponse updateGoalCompletion(Long userId, Long goalId, boolean completed) {
        TodoGoal goal = todoGoalRepository.findByIdAndUserIdAndDeletedAtIsNull(goalId, userId)
                .orElseThrow(() -> new RestApiException(TodoErrorCode.GOAL_NOT_FOUND));
        goal.setCompleted(completed);
        return TodoGoalResponse.from(goal);
    }

    @Transactional
    public void deleteTodo(Long userId, Long todoId) {
        getOwnedTodo(userId, todoId).delete();
    }

    @Transactional
    public void updateOrder(Long userId, List<TodoOrderItemRequest> requests) {
        Set<Long> ids = new HashSet<>();
        for (TodoOrderItemRequest request : requests) {
            if (!ids.add(request.todoId())) {
                throw new RestApiException(TodoErrorCode.INVALID_ORDER);
            }
        }

        List<TodoItem> items = todoItemRepository.findByIdInAndUserIdAndDeletedAtIsNull(ids, userId);
        if (items.size() != requests.size()) {
            throw new RestApiException(TodoErrorCode.INVALID_ORDER);
        }

        Map<Long, TodoItem> itemsById = new HashMap<>();
        items.forEach(item -> itemsById.put(item.getId(), item));
        requests.forEach(request -> itemsById.get(request.todoId()).moveTo(request.date(), request.position()));
    }

    private TodoItem getOwnedTodo(Long userId, Long todoId) {
        return todoItemRepository.findByIdAndUserIdAndDeletedAtIsNull(todoId, userId)
                .orElseThrow(() -> new RestApiException(TodoErrorCode.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public TodoPageResponse getTodoHistory(Long userId, int page, int size) {
        var pageable = PageRequest.of(page, size);
        var todoPage = todoItemRepository.findTodoHistory(userId, pageable);
        var responsePage = todoPage
                .map(TodoItemResponse::from);
        return TodoPageResponse.from(responsePage);
    }

    private void validateDueDate(LocalDate date, LocalDate dueDate) {
        if (date == null || (dueDate != null && dueDate.isBefore(date))) {
            throw new RestApiException(TodoErrorCode.INVALID_DATE_RANGE);
        }
    }

    private int findMaxPosition(Long userId, LocalDate date) {
        return todoItemRepository.findMaxPosition(userId, date);
    }

}
