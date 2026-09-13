package com.rest.server.domain.todo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.todo.dto.request.TodoOrderItemRequest;
import com.rest.server.domain.todo.entity.TodoItem;
import com.rest.server.domain.todo.entity.TodoGoal;
import com.rest.server.domain.todo.exception.TodoErrorCode;
import com.rest.server.domain.todo.repository.TodoGoalRepository;
import com.rest.server.domain.todo.repository.TodoItemRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TodoItemRepository todoItemRepository;

    @Mock
    private TodoGoalRepository todoGoalRepository;

    @InjectMocks
    private TodoService todoService;

    @Test
    void createsTodoAtTheEndOfTheRequestedDate() {
        User user = User.create("사용자");
        LocalDate date = LocalDate.of(2026, 8, 17);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(todoItemRepository.findMaxPosition(1L, date)).thenReturn(2);
        when(todoItemRepository.save(any(TodoItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = todoService.createTodo(1L, "  제목  ", "  설명  ", date, date.plusDays(2));

        ArgumentCaptor<TodoItem> captor = ArgumentCaptor.forClass(TodoItem.class);
        verify(todoItemRepository).save(captor.capture());
        TodoItem saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("제목");
        assertThat(saved.getDescription()).isEqualTo("설명");
        assertThat(saved.getPlanDate()).isEqualTo(date);
        assertThat(saved.getDueDate()).isEqualTo(date.plusDays(2));
        assertThat(saved.getPosition()).isEqualTo(3);
        assertThat(response.date()).isEqualTo(date);
    }

    @Test
    void rejectsTodoWithoutStartDate() {
        assertThatThrownBy(() -> todoService.createTodo(1L, "제목", "설명", null, null))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(TodoErrorCode.INVALID_DATE_RANGE);
    }

    @Test
    void movesTodoToAnotherStartDate() {
        User user = User.create("사용자");
        LocalDate originalDate = LocalDate.of(2026, 8, 17);
        TodoItem item = TodoItem.create(user, "제목", "", originalDate, null, 0);
        ReflectionTestUtils.setField(item, "id", 10L);
        when(todoItemRepository.findByIdInAndUserIdAndDeletedAtIsNull(anyCollection(), org.mockito.ArgumentMatchers.eq(1L)))
                .thenReturn(List.of(item));

        todoService.updateOrder(1L, List.of(new TodoOrderItemRequest(10L, originalDate.plusDays(2), 0)));

        assertThat(item.getPlanDate()).isEqualTo(originalDate.plusDays(2));
        assertThat(item.getPosition()).isZero();
    }

    @Test
    void rejectsDuplicateTodoIdsInOrderRequest() {
        LocalDate date = LocalDate.of(2026, 8, 17);
        List<TodoOrderItemRequest> request = List.of(
                new TodoOrderItemRequest(10L, date, 0),
                new TodoOrderItemRequest(10L, date, 1));

        assertThatThrownBy(() -> todoService.updateOrder(1L, request))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(TodoErrorCode.INVALID_ORDER);
    }

    @Test
    void createsGoalWithoutDates() {
        User user = User.create("사용자");
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(todoGoalRepository.save(any(TodoGoal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = todoService.createGoal(1L, "  목표 제목  ", "  목표 본문  ");

        ArgumentCaptor<TodoGoal> captor = ArgumentCaptor.forClass(TodoGoal.class);
        verify(todoGoalRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("목표 제목");
        assertThat(captor.getValue().getDescription()).isEqualTo("목표 본문");
        assertThat(response.completed()).isFalse();
    }

    @Test
    void changesGoalCompletion() {
        User user = User.create("사용자");
        TodoGoal goal = TodoGoal.create(user, "목표", "본문");
        ReflectionTestUtils.setField(goal, "id", 20L);
        when(todoGoalRepository.findByIdAndUserIdAndDeletedAtIsNull(20L, 1L)).thenReturn(Optional.of(goal));

        var response = todoService.updateGoalCompletion(1L, 20L, true);

        assertThat(goal.isCompleted()).isTrue();
        assertThat(response.completed()).isTrue();
    }
}
