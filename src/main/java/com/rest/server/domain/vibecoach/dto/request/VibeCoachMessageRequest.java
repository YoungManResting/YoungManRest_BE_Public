package com.rest.server.domain.vibecoach.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VibeCoachMessageRequest(
        @jakarta.validation.constraints.NotNull Long problemId,
        @NotBlank @Size(max = 4_000) String message,
        java.util.UUID conversationId) {
}
