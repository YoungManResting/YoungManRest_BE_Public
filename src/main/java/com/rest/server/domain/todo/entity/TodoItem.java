package com.rest.server.domain.todo.entity;

import java.time.LocalDate;

import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "todo_item")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TodoItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "todo_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Column(name = "plan_date", nullable = false)
    private LocalDate planDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    @Column(name = "position", nullable = false)
    private int position;

    private TodoItem(
            User user,
            String title,
            String description,
            LocalDate planDate,
            LocalDate dueDate,
            int position) {
        validateDates(planDate, dueDate);
        this.user = user;
        this.title = title;
        this.description = description;
        this.planDate = planDate;
        this.dueDate = dueDate;
        this.position = position;
    }

    public static TodoItem create(
            User user,
            String title,
            String description,
            LocalDate planDate,
            LocalDate dueDate,
            int position) {
        return new TodoItem(user, title, description, planDate, dueDate, position);
    }

    public void update(String title, String description, LocalDate planDate, LocalDate dueDate, int position) {
        validateDates(planDate, dueDate);
        this.title = title;
        this.description = description;
        this.planDate = planDate;
        this.dueDate = dueDate;
        this.position = position;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void moveTo(LocalDate planDate, int position) {
        this.planDate = planDate;
        this.position = position;
        if (dueDate != null && dueDate.isBefore(planDate)) {
            dueDate = null;
        }
    }

    private static void validateDates(LocalDate planDate, LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(planDate)) {
            throw new IllegalArgumentException("마감일은 할 일 날짜보다 빠를 수 없습니다.");
        }
    }
}
