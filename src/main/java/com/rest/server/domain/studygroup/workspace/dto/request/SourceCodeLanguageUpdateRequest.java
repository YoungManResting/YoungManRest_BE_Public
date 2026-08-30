package com.rest.server.domain.studygroup.workspace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SourceCodeLanguageUpdateRequest(
        @NotBlank @Pattern(regexp = "JAVA|PYTHON") String language) {
}
