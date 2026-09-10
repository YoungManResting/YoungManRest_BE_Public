package com.rest.server.domain.aicompetency.dto.response;

import java.util.List;
import java.util.UUID;

public record AiCommunitySnapshot(
        Viewer viewer, List<ChatMessageResponse> chatMessages,
        List<ClearEventResponse> clearEvents, Ticket realtime) {
    public record Viewer(UUID actorKey, String displayName, boolean authenticated, int avatarNumber) {}
    public record Ticket(String webSocketUrl, String documentName, String token) {}
}

