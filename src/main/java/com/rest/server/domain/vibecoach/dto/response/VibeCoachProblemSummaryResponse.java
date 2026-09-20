package com.rest.server.domain.vibecoach.dto.response;

public record VibeCoachProblemSummaryResponse(
        long id,
        String slug,
        String title,
        String thumbnailUrl,
        String thumbnailAlt,
        int displayOrder) {
}
