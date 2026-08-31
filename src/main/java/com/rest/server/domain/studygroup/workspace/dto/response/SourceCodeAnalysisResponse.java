package com.rest.server.domain.studygroup.workspace.dto.response;

import java.time.Instant;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeAnalysis;

public record SourceCodeAnalysisResponse(
        Long analysisId,
        int version,
        String versionLabel,
        String model,
        String title,
        String summary,
        String timeComplexity,
        String spaceComplexity,
        String mermaidCode,
        Instant createdAt) {

    public static SourceCodeAnalysisResponse from(StudyGroupSourceCodeAnalysis analysis) {
        return new SourceCodeAnalysisResponse(
                analysis.getId(),
                analysis.getVersionNumber(),
                "V" + analysis.getVersionNumber(),
                analysis.getModel(),
                analysis.getTitle(),
                analysis.getSummary(),
                analysis.getTimeComplexity(),
                analysis.getSpaceComplexity(),
                analysis.getMermaidCode(),
                analysis.getCreatedAt());
    }
}
