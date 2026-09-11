package com.rest.server.domain.whatis.dto.response;

import java.time.Instant;
import java.util.List;
import com.rest.server.domain.whatis.entity.WhatIsArticle;
import com.rest.server.domain.whatis.entity.WhatIsStatus;

public record WhatIsArticleResponse(
        Long id, String topic, WhatIsStatus status, String title, String slug,
        String articleMarkdown, String metaTitle, String metaDescription,
        List<String> primaryKeywords, List<WhatIsContent.Faq> faqs,
        List<WhatIsContent.Source> sources, String errorMessage,
        Instant createdAt, Instant publishedAt, Instant updatedAt) {
    public static WhatIsArticleResponse from(WhatIsArticle a, boolean detail) {
        return new WhatIsArticleResponse(a.getId(), a.getTopic(), a.getStatus(), a.getTitle(),
                a.getSlug(), detail ? a.getArticleMarkdown() : null, a.getMetaTitle(),
                a.getMetaDescription(), a.getPrimaryKeywords(), detail ? a.getFaqs() : List.of(),
                detail ? a.getSources() : List.of(), a.getErrorMessage(),
                a.getCreatedAt(), a.getPublishedAt(), a.getUpdatedAt());
    }
}
