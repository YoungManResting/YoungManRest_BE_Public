package com.rest.server.domain.vibecoach.service;

import com.fasterxml.jackson.databind.JsonNode;

public record VibeCoachTaskData(
        long problemId,
        String title,
        String learningObjective,
        String scenario,
        JsonNode constraints,
        JsonNode expectedOutput,
        JsonNode rubric,
        String exemplarPrompt,
        String exemplarResponse,
        JsonNode evaluationGuidelines) {
}
