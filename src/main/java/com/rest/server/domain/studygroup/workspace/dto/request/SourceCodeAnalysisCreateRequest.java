package com.rest.server.domain.studygroup.workspace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SourceCodeAnalysisCreateRequest(
        @NotBlank
        @Size(max = 100_000)
        String sourceCode) {
}
