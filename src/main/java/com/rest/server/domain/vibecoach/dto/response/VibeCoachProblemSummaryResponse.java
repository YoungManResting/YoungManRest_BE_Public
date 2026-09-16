package com.rest.server.domain.vibecoach.dto.response;

import com.rest.server.domain.vibecoach.entity.VibeCoachProblem;

public record VibeCoachProblemSummaryResponse(
        long id,
        String slug,
        String title,
        String thumbnailUrl,
        String thumbnailAlt,
        int displayOrder) {

    public static VibeCoachProblemSummaryResponse from(VibeCoachProblem problem) {
        return new VibeCoachProblemSummaryResponse(
                problem.getId(),
                problem.getSlug(),
                problem.getTitle(),
                problem.getThumbnailUrl(),
                problem.getThumbnailAlt(),
                problem.getDisplayOrder());
    }
}
