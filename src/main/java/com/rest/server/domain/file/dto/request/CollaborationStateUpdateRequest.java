package com.rest.server.domain.file.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CollaborationStateUpdateRequest(
        @NotBlank String state,
        String content) {
}
