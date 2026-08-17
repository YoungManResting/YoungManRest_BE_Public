package com.rest.server.domain.form.dto.response;

import java.util.List;

import com.rest.server.domain.form.entity.Form;
import com.rest.server.domain.form.entity.FormField;

public record FormDefinitionResponse(
        String slug,
        String title,
        String subtitle,
        List<FormField> fields) {

    public static FormDefinitionResponse from(Form form) {
        return new FormDefinitionResponse(
                form.getSlug(),
                form.getTitle(),
                form.getSubtitle(),
                form.getFields());
    }
}
