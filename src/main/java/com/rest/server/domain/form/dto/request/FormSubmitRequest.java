package com.rest.server.domain.form.dto.request;

import java.util.Map;

import jakarta.validation.constraints.NotNull;

public record FormSubmitRequest(
        @NotNull Map<String, String> answers) {
}
