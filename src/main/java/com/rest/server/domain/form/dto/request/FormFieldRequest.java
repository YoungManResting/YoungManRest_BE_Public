package com.rest.server.domain.form.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FormFieldRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 200) String description,
        @Size(max = 100) String placeholder,
        boolean required) {
}
