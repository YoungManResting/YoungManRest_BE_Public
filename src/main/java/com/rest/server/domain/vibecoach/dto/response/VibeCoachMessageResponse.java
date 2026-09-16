package com.rest.server.domain.vibecoach.dto.response;

public record VibeCoachMessageResponse(
        java.util.UUID conversationId,
        String answer,
        String evaluation,
        int score) {
}
