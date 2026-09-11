package com.rest.server.domain.whatis.dto.response;

import java.util.List;

/** Structured authoring output whose citations reference server-issued source IDs only. */
public record WhatIsGeneratedContent(
        String title, String metaTitle, String metaDescription,
        List<String> primaryKeywords, String articleMarkdown,
        List<Faq> faqs) {
    public record Faq(String question, String answer, List<String> citationIds) {}
}
