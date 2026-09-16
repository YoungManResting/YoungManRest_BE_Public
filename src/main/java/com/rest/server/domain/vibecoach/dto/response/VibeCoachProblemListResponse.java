package com.rest.server.domain.vibecoach.dto.response;

import java.util.List;

public record VibeCoachProblemListResponse(
        String audienceName,
        String audienceSlug,
        List<VibeCoachProblemSummaryResponse> problems) {
}
