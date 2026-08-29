package com.rest.server.domain.mandalart.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MandalartSaveRequest(
        @NotNull @Size(min = 81, max = 81) List<@Valid MandalartCellRequest> cells) {
}
