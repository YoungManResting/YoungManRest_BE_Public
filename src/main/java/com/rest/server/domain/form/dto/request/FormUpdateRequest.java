package com.rest.server.domain.form.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FormUpdateRequest(
        @NotBlank @Size(max = 100) @Pattern(regexp = "^[a-z0-9-]+$", message = "주소는 영소문자, 숫자, 하이픈만 사용할 수 있습니다.") String slug,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String subtitle,
        @NotEmpty List<@Valid FormFieldRequest> fields,
        boolean published) {
}
