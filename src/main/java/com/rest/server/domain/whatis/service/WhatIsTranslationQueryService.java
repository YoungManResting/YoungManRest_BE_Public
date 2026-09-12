package com.rest.server.domain.whatis.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.rest.server.domain.whatis.dto.response.*;
import com.rest.server.domain.whatis.entity.*;
import com.rest.server.domain.whatis.repository.*;
import com.rest.server.domain.whatis.exception.WhatIsErrorCode;
import com.rest.server.global.exception.RestApiException;

@Service
@RequiredArgsConstructor
public class WhatIsTranslationQueryService {
    private final WhatIsArticleRepository articles;
    private final WhatIsArticleTranslationRepository translations;

    @Transactional(readOnly = true)
    public List<String> locales() {
        return translations.findPublicLocales();
    }

    @Transactional(readOnly = true)
    public List<WhatIsTranslationSummary> list(String locale) {
        WhatIsTranslationLocale.fromCode(locale);
        return translations.findPublicByLocale(locale);
    }

    @Transactional(readOnly = true)
    public WhatIsLocalizedArticleResponse detail(String locale, String slug) {
        WhatIsTranslationLocale.fromCode(locale);
        var translation = translations.findPublicDetail(locale, slug).orElseThrow(this::notFound);
        var article = articles.findById(translation.getArticleId()).orElseThrow(this::notFound);
        return WhatIsLocalizedArticleResponse.from(translation, alternates(article));
    }

    @Transactional(readOnly = true)
    public List<WhatIsLanguageAlternate> koreanAlternates(String slug) {
        var article = articles.findBySlugAndStatusAndDeletedAtIsNull(slug, WhatIsStatus.PUBLISHED)
                .orElseThrow(this::notFound);
        return alternates(article);
    }

    private List<WhatIsLanguageAlternate> alternates(WhatIsArticle article) {
        var result = new ArrayList<WhatIsLanguageAlternate>();
        result.add(new WhatIsLanguageAlternate("ko", "ko", article.getSlug()));
        for (var translation : translations.findPublicAlternates(article.getId())) {
            var locale = WhatIsTranslationLocale.fromCode(translation.getLocale());
            result.add(new WhatIsLanguageAlternate(locale.getCode(), locale.getLanguageTag(), translation.getSlug()));
        }
        return List.copyOf(result);
    }

    private RestApiException notFound() {
        return new RestApiException(WhatIsErrorCode.NOT_FOUND);
    }
}
