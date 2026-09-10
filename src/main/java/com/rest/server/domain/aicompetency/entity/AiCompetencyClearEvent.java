package com.rest.server.domain.aicompetency.entity;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "ai_competency_clear_event")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiCompetencyClearEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private AiCompetencyActor actor;
    @Column(nullable = false, length = 100)
    private String displayName;
    @Column(nullable = false)
    private int avatarNumber;
    @Column(nullable = false)
    private UUID clientCompletionId;
    @Column(nullable = false, length = 32)
    private String gameSlug;
    @Column(nullable = false, length = 50)
    private String gameTitle;
    @Column(nullable = false, length = 8)
    private String mode;
    @Column(nullable = false)
    private Instant completedAt;

    public static AiCompetencyClearEvent create(AiCompetencyActor actor, String displayName, UUID clientCompletionId, String gameSlug, String gameTitle, String mode) {
        var event = new AiCompetencyClearEvent();
        event.actor = actor;
        event.displayName = displayName;
        event.avatarNumber = actor.getAvatarNumber();
        event.clientCompletionId = clientCompletionId;
        event.gameSlug = gameSlug;
        event.gameTitle = gameTitle;
        event.mode = mode;
        // Keep the initial response identical to a subsequent database read.
        event.completedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        return event;
    }
}
