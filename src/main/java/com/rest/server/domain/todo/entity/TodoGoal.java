package com.rest.server.domain.todo.entity;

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
@Table(name = "todo_goal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TodoGoal extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    private TodoGoal(User user, String title, String description) {
        this.user = user;
        this.title = title;
        this.description = description;
    }

    public static TodoGoal create(User user, String title, String description) {
        return new TodoGoal(user, title, description);
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
