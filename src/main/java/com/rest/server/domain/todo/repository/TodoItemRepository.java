package com.rest.server.domain.todo.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.todo.entity.TodoItem;

public interface TodoItemRepository extends JpaRepository<TodoItem, Long> {

    List<TodoItem> findByUserIdAndDeletedAtIsNullOrderByPlanDateAscPositionAscIdAsc(Long userId);

    Page<TodoItem> findByUserIdAndDeletedAtIsNull(Long userId, Pageable pageable);

    @Query("""
            select todo
            from TodoItem todo
            where todo.user.id = :userId
              and todo.deletedAt is null
            order by
              case when todo.planDate is null then 1 else 0 end asc,
              todo.planDate desc,
              todo.position asc,
              todo.id desc
            """)
    Page<TodoItem> findTodoHistory(@Param("userId") Long userId, Pageable pageable);

    @Query("""
            select todo from TodoItem todo
            where todo.user.id = :userId and todo.deletedAt is null and todo.planDate is not null
            order by todo.planDate desc, todo.position asc, todo.id desc
            """)
    Page<TodoItem> findScheduledTodoHistory(@Param("userId") Long userId, Pageable pageable);

    @Query("""
            select todo from TodoItem todo
            where todo.user.id = :userId and todo.deletedAt is null and todo.planDate is null
            order by todo.position asc, todo.id desc
            """)
    Page<TodoItem> findUndatedTodoHistory(@Param("userId") Long userId, Pageable pageable);

    List<TodoItem> findByUserIdAndPlanDateAndDeletedAtIsNullOrderByPositionAscIdAsc(
            Long userId,
            LocalDate planDate);

    Optional<TodoItem> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);

    List<TodoItem> findByIdInAndUserIdAndDeletedAtIsNull(Collection<Long> ids, Long userId);

    @Query("""
            select coalesce(max(todo.position), -1)
            from TodoItem todo
            where todo.user.id = :userId
              and todo.planDate = :planDate
              and todo.deletedAt is null
            """)
    int findMaxPosition(@Param("userId") Long userId, @Param("planDate") LocalDate planDate);

    @Query("""
            select coalesce(max(todo.position), -1)
            from TodoItem todo
            where todo.user.id = :userId
              and todo.planDate is null
              and todo.deletedAt is null
            """)
    int findMaxUndatedPosition(@Param("userId") Long userId);
}
