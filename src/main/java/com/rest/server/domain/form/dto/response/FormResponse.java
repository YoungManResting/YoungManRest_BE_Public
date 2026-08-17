package com.rest.server.domain.form.dto.response;

import java.time.Instant;
import java.util.List;

import com.rest.server.domain.form.entity.Form;
import com.rest.server.domain.form.entity.FormField;

public record FormResponse(
        Long formId,
        String slug,
        String title,
        String subtitle,
        List<FormField> fields,
        boolean published,
        Instant createdAt) {

    public static FormResponse from(Form form) {
        return new FormResponse(
                form.getId(),
                form.getSlug(),
                form.getTitle(),
                form.getSubtitle(),
                form.getFields(),
                form.isPublished(),
                form.getCreatedAt());
    }
}
