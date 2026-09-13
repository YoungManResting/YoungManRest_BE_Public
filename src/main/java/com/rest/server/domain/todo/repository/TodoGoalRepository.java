package com.rest.server.domain.todo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.todo.entity.TodoGoal;

public interface TodoGoalRepository extends JpaRepository<TodoGoal, Long> {

    List<TodoGoal> findByUserIdAndDeletedAtIsNullOrderByCompletedAscCreatedAtDescIdDesc(Long userId);

    Optional<TodoGoal> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);
}
