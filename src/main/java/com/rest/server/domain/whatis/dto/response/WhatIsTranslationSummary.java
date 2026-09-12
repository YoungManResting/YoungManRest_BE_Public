package com.rest.server.domain.whatis.dto.response;

import java.time.Instant;

public record WhatIsTranslationSummary(Long articleId, String slug, String title,
        String metaDescription, Instant updatedAt) {}
