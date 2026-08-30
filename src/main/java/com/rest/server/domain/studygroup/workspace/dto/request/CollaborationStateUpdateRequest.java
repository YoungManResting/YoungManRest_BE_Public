package com.rest.server.domain.studygroup.workspace.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CollaborationStateUpdateRequest(
        @NotBlank String state,
        String content) {
}
