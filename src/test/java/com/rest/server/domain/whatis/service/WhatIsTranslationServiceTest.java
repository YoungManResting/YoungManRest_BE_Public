package com.rest.server.domain.whatis.service;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.entity.WhatIsArticle;
import com.rest.server.domain.whatis.entity.WhatIsTranslationStatus;
import com.rest.server.domain.whatis.repository.WhatIsArticleRepository;
import com.rest.server.domain.whatis.repository.WhatIsArticleTranslationRepository;
import com.rest.server.global.support.DataJpaSupport;
import static org.assertj.core.api.Assertions.assertThat;

@Import(WhatIsTranslationService.class)
class WhatIsTranslationServiceTest extends DataJpaSupport {
    @Autowired WhatIsTranslationService service;
    @Autowired WhatIsArticleRepository articles;
    @Autowired WhatIsArticleTranslationRepository translations;

    @Test
    void publishesEnglishBeforeSchedulingNineTranslationsWithEnglishOnlyInput() {
        var article = article();
        service.scheduleEnglish(article.getId());
        var english = translations.findByArticleIdAndLocaleAndDeletedAtIsNull(article.getId(), "en").orElseThrow();
        assertThat(translations.findAllByArticleIdAndDeletedAtIsNullOrderByLocale(article.getId())).hasSize(1);
        var work = service.claim(english.getId());
        assertThat(work.source().title()).isEqualTo("한국어 원문");
        service.publish(work, content("English pivot"), "english-pivot");
        em.flush();
        var rows = translations.findAllByArticleIdAndDeletedAtIsNullOrderByLocale(article.getId());
        assertThat(rows).hasSize(10);
        var german = rows.stream().filter(t -> "de".equals(t.getLocale())).findFirst().orElseThrow();
        assertThat(german.getSourceTranslationId()).isEqualTo(english.getId());
        var germanWork = service.claim(german.getId());
        assertThat(germanWork.source().title()).isEqualTo("English pivot");
        assertThat(germanWork.source().articleMarkdown()).doesNotContain("한국어");
        assertThat(germanWork.sourceVersion()).isEqualTo(1);
    }

    @Test
    void failedEnglishNeverCreatesDownstreamRowsAndDeletedParentPreventsPublication() {
        var article = article();
        service.scheduleEnglish(article.getId());
        var english = translations.findByArticleIdAndLocaleAndDeletedAtIsNull(article.getId(), "en").orElseThrow();
        var work = service.claim(english.getId());
        service.fail(work, "번역 실패");
        assertThat(translations.findAllByArticleIdAndDeletedAtIsNullOrderByLocale(article.getId())).hasSize(1);
        assertThat(english.getPublishedAt()).isNull();
        service.scheduleEnglish(article.getId());
        var replacement = service.claim(english.getId());
        article.delete();
        service.publish(replacement, content("Deleted"), "deleted");
        assertThat(english.getPublishedAt()).isNull();
    }

    @Test
    void staleEnglishCannotPublishAfterKoreanVersionChanges() {
        var article = article();
        service.scheduleEnglish(article.getId());
        var english = translations.findByArticleIdAndLocaleAndDeletedAtIsNull(article.getId(), "en").orElseThrow();
        var oldWork = service.claim(english.getId());
        article.publish(content("새로운 한국어 원문"), article.getSlug());
        service.publish(oldWork, content("Stale result"), "stale");
        assertThat(english.getPublishedAt()).isNull();
        assertThat(english.getRequestedSourceVersion()).isEqualTo(2);
        assertThat(english.getGenerationStatus()).isEqualTo(WhatIsTranslationStatus.PENDING);
    }

    @Test
    void claimingGeneratingWorkDoesNotResubmitRequest() {
        var article = article();
        service.scheduleEnglish(article.getId());
        var english = translations.findByArticleIdAndLocaleAndDeletedAtIsNull(article.getId(), "en").orElseThrow();
        assertThat(service.claim(english.getId()).submit()).isTrue();
        assertThat(service.claim(english.getId()).submit()).isFalse();
    }

    private WhatIsArticle article() {
        var article = WhatIsArticle.create("번역 테스트", null);
        article.publish(content("한국어 원문"), "translation-test-" + java.util.UUID.randomUUID());
        return articles.saveAndFlush(article);
    }

    private WhatIsContent content(String title) {
        return new WhatIsContent(title, title, "Description", List.of("keyword"), "# " + title,
                List.of(), List.of());
    }
}
