package com.rest.server.domain.portfolio.dto.request;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PortfolioSaveRequest(
        @NotBlank @Size(max = 120) String title,
        @NotNull JsonNode content) {
}
