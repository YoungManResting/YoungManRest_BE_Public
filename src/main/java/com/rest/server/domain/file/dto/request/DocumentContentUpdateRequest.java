package com.rest.server.domain.file.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DocumentContentUpdateRequest(
        @NotNull @Size(max = 1_000_000) String content) {
}
