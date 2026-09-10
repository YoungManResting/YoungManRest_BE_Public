package com.rest.server.domain.aicompetency.dto.request;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;

public record ClearEventRequest(
        @NotNull UUID clientCompletionId,
        @NotBlank @Pattern(regexp = "practice|real") String mode) {
}

