package com.rest.server.domain.vibecoach.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.vibecoach.entity.VibeCoachProblem;

public record VibeCoachProblemResponse(
        long id,
        String audienceName,
        String audienceSlug,
        String slug,
        String title,
        String learningObjective,
        String scenario,
        JsonNode constraints,
        JsonNode expectedOutput,
        JsonNode rubric,
        String exemplarPrompt,
        String exemplarResponse,
        String thumbnailUrl,
        String thumbnailAlt,
        int displayOrder) {

    public static VibeCoachProblemResponse from(VibeCoachProblem problem) {
        return new VibeCoachProblemResponse(
                problem.getId(),
                problem.getAudience().getName(),
                problem.getAudience().getSlug(),
                problem.getSlug(),
                problem.getTitle(),
                problem.getLearningObjective(),
                problem.getScenario(),
                problem.getConstraints(),
                problem.getExpectedOutput(),
                problem.getRubric(),
                problem.getExemplarPrompt(),
                problem.getExemplarResponse(),
                problem.getThumbnailUrl(),
                problem.getThumbnailAlt(),
                problem.getDisplayOrder());
    }
}
