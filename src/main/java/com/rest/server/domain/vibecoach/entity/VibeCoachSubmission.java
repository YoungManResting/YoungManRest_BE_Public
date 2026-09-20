package com.rest.server.domain.vibecoach.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vibe_coach_submission")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VibeCoachSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "submission_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private VibeCoachConversation conversation;

    @Column(name = "attempt_no", nullable = false)
    private int attemptNo;

    @Column(name = "user_prompt", nullable = false, columnDefinition = "text")
    private String userPrompt;

    @Column(name = "ai_response", nullable = false, columnDefinition = "text")
    private String aiResponse;

    @Column(nullable = false, columnDefinition = "text")
    private String evaluation;

    @Column(nullable = false)
    private int score;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static VibeCoachSubmission create(VibeCoachConversation conversation, int attemptNo,
            String userPrompt, String aiResponse, String evaluation, int score, String modelName) {
        VibeCoachSubmission submission = new VibeCoachSubmission();
        submission.conversation = conversation;
        submission.attemptNo = attemptNo;
        submission.userPrompt = userPrompt;
        submission.aiResponse = aiResponse;
        submission.evaluation = evaluation;
        submission.score = score;
        submission.modelName = modelName;
        return submission;
    }

    @PrePersist
    private void initializeCreatedAt() {
        createdAt = Instant.now();
    }
}
