package com.rest.server.domain.aicompetency.dto.response;

import java.time.Instant;
import java.util.UUID;
import com.rest.server.domain.aicompetency.entity.AiCompetencyClearEvent;

public record ClearEventResponse(
        Long id, UUID actorKey, String displayName, int avatarNumber,
        String gameSlug, String gameTitle, String mode, Instant completedAt) {
    public static ClearEventResponse from(AiCompetencyClearEvent event) {
        return new ClearEventResponse(event.getId(), event.getActor().getActorKey(),
                event.getDisplayName(), event.getAvatarNumber(), event.getGameSlug(),
                event.getGameTitle(), event.getMode(), event.getCompletedAt());
    }
}

