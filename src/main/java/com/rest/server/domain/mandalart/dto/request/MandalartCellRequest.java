package com.rest.server.domain.mandalart.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MandalartCellRequest(
        @Min(0) @Max(8) int gridIndex,
        @Min(0) @Max(8) int cellIndex,
        @NotNull @Size(max = 120) String content) {
}
