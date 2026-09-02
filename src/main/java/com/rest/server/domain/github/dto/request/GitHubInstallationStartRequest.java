package com.rest.server.domain.github.dto.request;

import jakarta.validation.constraints.Size;

public record GitHubInstallationStartRequest(
        @Size(max = 500) String returnTo) {
}
