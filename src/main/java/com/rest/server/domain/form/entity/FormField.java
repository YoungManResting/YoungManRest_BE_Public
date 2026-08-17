package com.rest.server.domain.form.entity;

public record FormField(
        String key,
        String title,
        String description,
        String placeholder,
        boolean required) {
}
