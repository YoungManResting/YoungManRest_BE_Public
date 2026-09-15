package com.rest.server.domain.vibecoach.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VibeCoachMessageRequest(
        @NotBlank @Size(max = 4_000) String message,
        @Size(max = 255) String conversationId) {
}
