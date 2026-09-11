package com.rest.server.domain.whatis.dto.response;

import java.util.List;

public record WhatIsContent(
        String title, String metaTitle, String metaDescription,
        List<String> primaryKeywords, String articleMarkdown,
        List<Faq> faqs, List<Source> references) {
    public record Faq(String question, String answer, List<Source> citations) {}
    public record Source(String title, String url) {}
}
