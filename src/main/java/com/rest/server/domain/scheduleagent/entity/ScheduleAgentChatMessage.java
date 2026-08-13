package com.rest.server.domain.scheduleagent.entity;

import static jakarta.persistence.FetchType.LAZY;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "schedule_agent_chat_message")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ScheduleAgentChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_agent_chat_message_id")
    private Long id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "study_group_id", nullable = false)
    private StudyGroup studyGroup;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private ScheduleAgentChatRole role;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private ScheduleAgentChatMessage(
            UUID sessionId,
            StudyGroup studyGroup,
            User user,
            ScheduleAgentChatRole role,
            String content) {
        this.sessionId = Objects.requireNonNull(sessionId);
        this.studyGroup = Objects.requireNonNull(studyGroup);
        this.user = Objects.requireNonNull(user);
        this.role = Objects.requireNonNull(role);
        this.content = Objects.requireNonNull(content);
    }

    public static ScheduleAgentChatMessage create(
            UUID sessionId,
            StudyGroup studyGroup,
            User user,
            ScheduleAgentChatRole role,
            String content) {
        return new ScheduleAgentChatMessage(sessionId, studyGroup, user, role, content);
    }
}
