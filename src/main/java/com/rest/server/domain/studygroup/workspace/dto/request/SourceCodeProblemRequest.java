package com.rest.server.domain.studygroup.workspace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SourceCodeProblemRequest(
        @NotBlank @Size(max = 500) String problemKey,
        @NotBlank @Size(max = 200) String problemTitle) {
}
