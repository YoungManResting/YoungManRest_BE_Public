package com.rest.server.domain.whatis.service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rest.server.domain.admin.service.AdminAccessService;
import com.rest.server.domain.whatis.dto.response.WhatIsArticleResponse;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.dto.response.WhatIsResearchSource;
import com.rest.server.domain.whatis.entity.WhatIsArticle;
import com.rest.server.domain.whatis.entity.WhatIsGenerationPhase;
import com.rest.server.domain.whatis.entity.WhatIsStatus;
import com.rest.server.domain.whatis.exception.WhatIsErrorCode;
import com.rest.server.domain.whatis.repository.WhatIsArticleRepository;
import com.rest.server.global.exception.RestApiException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WhatIsArticleService {
    private final WhatIsArticleRepository repository;
    private final AdminAccessService adminAccess;
    private final WhatIsTranslationService translations;

    @Transactional(readOnly = true)
    public List<WhatIsArticleResponse> adminList(Long userId) {
        adminAccess.requireAdmin(userId);
        return repository.findAllByDeletedAtIsNullOrderByCreatedAtDesc().stream()
                .map(a -> WhatIsArticleResponse.from(a, false)).toList();
    }

    @Transactional
    public WhatIsArticleResponse create(Long userId, String topic) {
        adminAccess.requireAdmin(userId);
        return WhatIsArticleResponse.from(repository.save(WhatIsArticle.create(topic, userId)), false);
    }

    @Transactional
    public WhatIsArticleResponse start(Long userId, Long id) {
        adminAccess.requireAdmin(userId);
        WhatIsArticle article = locked(id);
        if (article.getStatus() != WhatIsStatus.PENDING && article.getStatus() != WhatIsStatus.FAILED) {
            throw new RestApiException(WhatIsErrorCode.ALREADY_STARTED);
        }
        article.startGeneration();
        return WhatIsArticleResponse.from(article, false);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        adminAccess.requireAdmin(userId);
        locked(id).delete();
    }

    @Transactional(readOnly = true)
    public List<WhatIsArticleResponse> published() {
        return repository.findAllByStatusAndDeletedAtIsNullOrderByPublishedAtDesc(WhatIsStatus.PUBLISHED)
                .stream().map(a -> WhatIsArticleResponse.from(a, false)).toList();
    }

    @Transactional(readOnly = true)
    public WhatIsArticleResponse detail(String slug) {
        return WhatIsArticleResponse.from(repository.findBySlugAndStatusAndDeletedAtIsNull(
                slug, WhatIsStatus.PUBLISHED).orElseThrow(
                () -> new RestApiException(WhatIsErrorCode.NOT_FOUND)), true);
    }

    @Transactional(readOnly = true)
    public List<Generation> pendingGenerations() {
        return repository.findAllByStatusAndDeletedAtIsNullOrderByGenerationStartedAtAsc(WhatIsStatus.GENERATING)
                .stream().map(a -> new Generation(a.getId(), a.getTopic(), a.getGenerationPhase(),
                        a.getOpenaiResponseId(), a.getResearchSources(),
                        a.getGenerationStartedAt())).toList();
    }

    @Transactional
    public void attachResearch(Generation generation, String responseId, String model) {
        WhatIsArticle article = locked(generation.id());
        if (matches(article, generation)) article.attachResearchResponse(responseId, model);
    }

    @Transactional
    public void attachArticle(Generation generation, String responseId, List<WhatIsResearchSource> sources, String model) {
        WhatIsArticle article = locked(generation.id());
        if (matches(article, generation)) article.startArticleGeneration(responseId, sources, model);
    }

    @Transactional
    public void fail(Generation generation, String message) {
        WhatIsArticle article = locked(generation.id());
        if (matches(article, generation)) article.fail(message);
    }

    @Transactional
    public void publish(Generation generation, WhatIsContent content) {
        WhatIsArticle article = locked(generation.id());
        if (!matches(article, generation)) return;
        String slug = content.title().strip().replaceAll("[^\\p{L}\\p{N}]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.isBlank()) throw new IllegalArgumentException("제목에서 주소를 생성할 수 없습니다.");
        if (repository.existsBySlug(slug)
                || com.rest.server.domain.whatis.entity.WhatIsTranslationLocale.isReservedSlug(slug)) {
            slug += "-" + article.getId();
        }
        article.publish(content, slug);
        translations.scheduleEnglish(article.getId());
    }

    private boolean matches(WhatIsArticle article, Generation generation) {
        return article.getStatus() == WhatIsStatus.GENERATING
                && Objects.equals(article.getGenerationStartedAt(), generation.startedAt())
                && Objects.equals(article.getOpenaiResponseId(), generation.responseId())
                && article.getGenerationPhase() == generation.phase();
    }

    private WhatIsArticle locked(Long id) {
        return repository.findForUpdate(id).orElseThrow(() -> new RestApiException(WhatIsErrorCode.NOT_FOUND));
    }

    public record Generation(Long id, String topic, WhatIsGenerationPhase phase, String responseId,
            List<WhatIsResearchSource> researchSources, Instant startedAt) {}
}
