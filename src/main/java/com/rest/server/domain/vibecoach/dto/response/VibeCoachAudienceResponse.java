package com.rest.server.domain.vibecoach.dto.response;

import com.rest.server.domain.vibecoach.entity.VibeCoachAudience;

public record VibeCoachAudienceResponse(
        String name,
        String slug) {

    public static VibeCoachAudienceResponse from(VibeCoachAudience audience) {
        return new VibeCoachAudienceResponse(audience.getName(), audience.getSlug());
    }
}
