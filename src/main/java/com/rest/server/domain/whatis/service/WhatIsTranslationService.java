package com.rest.server.domain.whatis.service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.entity.*;
import com.rest.server.domain.whatis.exception.WhatIsErrorCode;
import com.rest.server.domain.whatis.repository.WhatIsArticleRepository;
import com.rest.server.domain.whatis.repository.WhatIsArticleTranslationRepository;
import com.rest.server.global.exception.RestApiException;

@Service
@RequiredArgsConstructor
public class WhatIsTranslationService {
    private final WhatIsArticleRepository articles;
    private final WhatIsArticleTranslationRepository translations;

    @Transactional
    public void scheduleEnglish(Long articleId) {
        var article = lockedArticle(articleId);
        schedule(article, WhatIsTranslationLocale.EN, null, article.getContentVersion());
    }

    @Transactional(readOnly = true)
    public List<Long> workIds() {
        return translations.findWorkIds(PageRequest.of(0, 30));
    }

    @Transactional
    public Work claim(Long id) {
        var candidate = translations.findById(id).filter(t -> !t.isDeleted()).orElse(null);
        if (candidate == null) return null;
        // Every mutation locks parent before translation; English fan-out follows the same order.
        var article = articles.findForUpdate(candidate.getArticleId()).orElse(null);
        if (article == null || article.getStatus() != WhatIsStatus.PUBLISHED) return null;
        var translation = translations.findForUpdate(id).orElse(null);
        if (translation == null || (translation.getGenerationStatus() != WhatIsTranslationStatus.PENDING
                && translation.getGenerationStatus() != WhatIsTranslationStatus.GENERATING)) return null;
        var source = source(article, translation);
        if (source == null) return null;
        boolean submit = translation.getGenerationStatus() == WhatIsTranslationStatus.PENDING;
        if (submit) translation.start();
        return new Work(id, article.getId(), translation.getLocale(), translation.getAttemptId(),
                translation.getRequestedSourceVersion(), translation.getOpenaiResponseId(),
                translation.getGenerationStartedAt(), submit, source);
    }

    @Transactional
    public void attach(Work work, String responseId, String model) {
        var translation = current(work);
        if (translation != null) translation.attachResponse(responseId, model);
    }

    @Transactional
    public void fail(Work work, String message) {
        var translation = current(work);
        if (translation != null) translation.fail(message);
    }

    @Transactional
    public void publish(Work work, WhatIsContent content, String slug) {
        var translation = current(work);
        if (translation == null) return;
        if (translation.getSlug() == null && translations.existsByLocaleAndSlug(work.locale(), slug)) {
            slug = slug.substring(0, Math.min(slug.length(), 210)).replaceAll("-+$", "") + "-" + work.id();
        }
        translation.publish(content, slug);
        if ("en".equals(work.locale())) {
            var article = lockedArticle(work.articleId());
            Arrays.stream(WhatIsTranslationLocale.values()).filter(locale -> locale != WhatIsTranslationLocale.EN)
                    .forEach(locale -> schedule(article, locale, translation.getId(), translation.getContentVersion()));
        }
    }

    private WhatIsArticleTranslation current(Work work) {
        var article = articles.findForUpdate(work.articleId()).orElse(null);
        if (article == null || article.getStatus() != WhatIsStatus.PUBLISHED) return null;
        var translation = translations.findForUpdate(work.id()).orElse(null);
        if (translation == null || !translation.matches(work.attemptId())) return null;
        if (source(article, translation) == null) return null;
        return translation;
    }

    private WhatIsContent source(WhatIsArticle article, WhatIsArticleTranslation translation) {
        if ("en".equals(translation.getLocale())) {
            if (article.getContentVersion() != translation.getRequestedSourceVersion()) {
                translation.schedule(article.getContentVersion());
                return null;
            }
            return new WhatIsContent(article.getTitle(), article.getMetaTitle(), article.getMetaDescription(),
                    article.getPrimaryKeywords(), article.getArticleMarkdown(), article.getFaqs(), article.getSources());
        }
        var english = translations.findById(translation.getSourceTranslationId())
                .filter(t -> !t.isDeleted() && t.getPublishedAt() != null && "en".equals(t.getLocale())
                        && t.getArticleId().equals(article.getId())).orElse(null);
        if (english == null) {
            translation.fail("발행된 영어 기준본이 없습니다.");
            return null;
        }
        if (english.getContentVersion() != translation.getRequestedSourceVersion()) {
            translation.schedule(english.getContentVersion());
            return null;
        }
        return new WhatIsContent(english.getTitle(), english.getMetaTitle(), english.getMetaDescription(),
                english.getPrimaryKeywords(), english.getArticleMarkdown(), english.getFaqs(), english.getSources());
    }

    private void schedule(WhatIsArticle article, WhatIsTranslationLocale locale, Long pivotId, int version) {
        var translation = translations.findByArticleIdAndLocaleAndDeletedAtIsNull(article.getId(), locale.getCode());
        if (translation.isPresent()) translation.get().schedule(version);
        else translations.save(WhatIsArticleTranslation.create(article.getId(), locale, pivotId, version));
    }

    private WhatIsArticle lockedArticle(Long id) {
        return articles.findForUpdate(id).filter(a -> a.getStatus() == WhatIsStatus.PUBLISHED).orElseThrow(this::notFound);
    }

    private RestApiException notFound() {
        return new RestApiException(WhatIsErrorCode.NOT_FOUND);
    }

    public record Work(Long id, Long articleId, String locale, UUID attemptId, int sourceVersion,
            String responseId, Instant startedAt, boolean submit, WhatIsContent source) {}
}
