package com.rest.server.domain.aicompetency.dto.request;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatMessageRequest(
        @NotNull UUID clientMessageId,
        @NotBlank @Size(max = 1200) String content) {
}

