package com.rest.server.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record MobileSessionRequest(
        @NotBlank String code,
        @NotBlank String state,
        @NotBlank String codeVerifier) {
}
