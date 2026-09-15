package com.rest.server.domain.vibecoach.dto.response;

public record VibeCoachMessageResponse(
        String conversationId,
        String answer,
        String evaluation,
        int score) {
}
