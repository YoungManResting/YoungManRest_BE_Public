package com.rest.server.domain.vibecoach.entity;

import java.time.Instant;
import java.util.UUID;

import com.rest.server.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vibe_coach_conversation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VibeCoachConversation {

    @Id
    @Column(name = "conversation_id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private VibeCoachProblem problem;

    @Column(name = "openai_conversation_id", nullable = false, length = 255, unique = true)
    private String openAiConversationId;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "best_score")
    private Integer bestScore;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static VibeCoachConversation create(User user, VibeCoachProblem problem, String openAiConversationId) {
        VibeCoachConversation conversation = new VibeCoachConversation();
        conversation.id = UUID.randomUUID();
        conversation.user = user;
        conversation.problem = problem;
        conversation.openAiConversationId = openAiConversationId;
        return conversation;
    }

    public int recordScore(int score) {
        attemptCount++;
        bestScore = bestScore == null ? score : Math.max(bestScore, score);
        updatedAt = Instant.now();
        return attemptCount;
    }

    @PrePersist
    private void initializeTimestamps() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }
}
