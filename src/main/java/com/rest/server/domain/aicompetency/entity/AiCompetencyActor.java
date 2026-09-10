package com.rest.server.domain.aicompetency.entity;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "ai_competency_actor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiCompetencyActor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private UUID actorKey;
    private Long userId;
    @Column(length = 64)
    private String guestTokenHash;
    private Instant guestExpiresAt;
    @Column(nullable = false)
    private int avatarNumber;

    public static AiCompetencyActor create(Long userId, String hash, Instant expiresAt, int avatarNumber) {
        var actor = new AiCompetencyActor();
        actor.actorKey = UUID.randomUUID();
        actor.userId = userId;
        actor.guestTokenHash = hash;
        actor.guestExpiresAt = expiresAt;
        actor.avatarNumber = avatarNumber;
        return actor;
    }
}

