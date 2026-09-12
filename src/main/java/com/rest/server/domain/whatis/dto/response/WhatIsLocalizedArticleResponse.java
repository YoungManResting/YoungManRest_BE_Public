package com.rest.server.domain.whatis.dto.response;

import java.time.Instant;
import java.util.List;
import com.rest.server.domain.whatis.entity.WhatIsArticleTranslation;

public record WhatIsLocalizedArticleResponse(Long id, Long articleId, String locale, String title, String slug,
        String articleMarkdown, String metaTitle, String metaDescription, List<String> primaryKeywords,
        List<WhatIsContent.Faq> faqs, List<WhatIsContent.Source> sources, Instant publishedAt, Instant updatedAt,
        List<WhatIsLanguageAlternate> alternates) {
    public static WhatIsLocalizedArticleResponse from(WhatIsArticleTranslation t, List<WhatIsLanguageAlternate> alternates) {
        return new WhatIsLocalizedArticleResponse(t.getId(), t.getArticleId(), t.getLocale(), t.getTitle(), t.getSlug(),
                t.getArticleMarkdown(), t.getMetaTitle(), t.getMetaDescription(), t.getPrimaryKeywords(), t.getFaqs(),
                t.getSources(), t.getPublishedAt(), t.getContentUpdatedAt(), alternates);
    }
}
