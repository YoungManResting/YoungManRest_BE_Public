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
@Table(name = "ai_competency_chat_message")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiCompetencyChatMessage {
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
    private UUID clientMessageId;
    @Column(nullable = false, length = 300)
    private String content;
    @Column(nullable = false)
    private Instant createdAt;

    public static AiCompetencyChatMessage create(AiCompetencyActor actor, String displayName, UUID clientMessageId, String content) {
        var event = new AiCompetencyChatMessage();
        event.actor = actor;
        event.displayName = displayName;
        event.avatarNumber = actor.getAvatarNumber();
        event.clientMessageId = clientMessageId;
        event.content = content;
        // PostgreSQL stores microseconds; retries must return the exact same timestamp.
        event.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        return event;
    }
}
