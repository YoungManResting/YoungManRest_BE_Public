package com.rest.server.domain.aicompetency.dto.response;

import java.time.Instant;
import java.util.UUID;
import com.rest.server.domain.aicompetency.entity.AiCompetencyChatMessage;

public record ChatMessageResponse(
        Long id, UUID clientMessageId, UUID actorKey, String displayName,
        int avatarNumber, String content, Instant createdAt) {
    public static ChatMessageResponse from(AiCompetencyChatMessage message) {
        return new ChatMessageResponse(message.getId(), message.getClientMessageId(),
                message.getActor().getActorKey(), message.getDisplayName(),
                message.getAvatarNumber(), message.getContent(), message.getCreatedAt());
    }
}

