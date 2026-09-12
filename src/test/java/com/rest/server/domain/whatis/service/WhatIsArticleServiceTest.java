package com.rest.server.domain.whatis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import com.rest.server.domain.admin.service.AdminAccessService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.entity.WhatIsStatus;
import com.rest.server.domain.whatis.repository.WhatIsArticleRepository;
import com.rest.server.domain.whatis.repository.WhatIsArticleTranslationRepository;
import com.rest.server.global.exception.RestApiException;
import com.rest.server.global.support.DataJpaSupport;

@Import({WhatIsArticleService.class, WhatIsTranslationService.class, AdminAccessService.class})
class WhatIsArticleServiceTest extends DataJpaSupport {
    @Autowired WhatIsArticleService service;
    @Autowired WhatIsArticleRepository repository;
    @Autowired WhatIsArticleTranslationRepository translations;
    private Long adminId;

    @BeforeEach
    void createAdminInTestDatabase() {
        var user = User.create("what-is-admin");
        em.persist(user);
        em.flush();
        adminId = user.getId();
        em.createNativeQuery("UPDATE users SET is_admin = true WHERE user_id = :id")
                .setParameter("id", adminId).executeUpdate();
        em.clear();
    }

    @Test
    void persistsTopicAndPublishesIndependentTitleWithSeo() {
        var row = service.create(adminId, "  평가 항목과 현실적인 준비 방법  ");
        assertThat(row.topic()).isEqualTo("평가 항목과 현실적인 준비 방법");
        assertThat(service.published()).noneMatch(a -> a.id().equals(row.id()));
        service.start(adminId, row.id());
        em.flush();
        em.clear();
        var generation = service.pendingGenerations().getFirst();
        service.attachResearch(generation, "resp_test", "gpt-5.6-terra");
        em.flush();
        em.clear();
        var attached = service.pendingGenerations().getFirst();
        service.publish(attached, content());
        em.flush();
        em.clear();
        var published = service.detail("AI-역량검사는-무엇을-평가하나요");
        assertThat(published.status()).isEqualTo(WhatIsStatus.PUBLISHED);
        assertThat(published.title()).isNotEqualTo(published.topic());
        assertThat(published.metaDescription()).isEqualTo("평가 기준과 준비법을 설명합니다.");
        assertThat(published.faqs()).hasSize(1);
        assertThat(published.sources()).hasSize(1);
        assertThat(published.publishedAt()).isNotNull();
        var english = translations.findByArticleIdAndLocaleAndDeletedAtIsNull(row.id(), "en").orElseThrow();
        assertThat(english.getRequestedSourceVersion()).isEqualTo(1);
    }

    @Test
    void rejectsDuplicateStartAndIgnoresStaleResultAfterRetry() {
        var row = service.create(adminId, "토픽");
        service.start(adminId, row.id());
        var previous = service.pendingGenerations().getFirst();
        assertThatThrownBy(() -> service.start(adminId, row.id())).isInstanceOf(RestApiException.class);
        service.fail(previous, "생성 실패");
        service.start(adminId, row.id());
        service.publish(previous, content());
        assertThat(repository.findById(row.id()).orElseThrow().getStatus()).isEqualTo(WhatIsStatus.GENERATING);
    }

    @Test
    void softDeletesArticleAndRemovesItFromAdminAndPublicLists() {
        var row = service.create(adminId, "삭제할 토픽");
        service.start(adminId, row.id());
        var generation = service.pendingGenerations().stream()
                .filter(item -> item.id().equals(row.id())).findFirst().orElseThrow();
        service.publish(generation, content());

        service.delete(adminId, row.id());
        em.flush();
        em.clear();

        assertThat(repository.findById(row.id()).orElseThrow().isDeleted()).isTrue();
        assertThat(service.adminList(adminId)).noneMatch(item -> item.id().equals(row.id()));
        assertThat(service.published()).noneMatch(item -> item.id().equals(row.id()));
        assertThatThrownBy(() -> service.detail("AI-역량검사는-무엇을-평가하나요"))
                .isInstanceOf(RestApiException.class);
    }

    @Test
    void rejectsNonAdminRegistrationAndGeneration() {
        var user = User.create("what-is-reader");
        em.persist(user);
        em.flush();
        assertThatThrownBy(() -> service.create(user.getId(), "토픽")).isInstanceOf(RestApiException.class);
        assertThatThrownBy(() -> service.start(user.getId(), 1L)).isInstanceOf(RestApiException.class);
        assertThatThrownBy(() -> service.delete(user.getId(), 1L)).isInstanceOf(RestApiException.class);
    }

    @Test
    void existingArticleIsMigratedAndUnpublishedSlugIsNotPublic() {
        assertThat(service.detail("오픈소스란-무엇이며-GitHub는-어떻게-성장하고-수익을-내나요").articleMarkdown())
                .contains("GitHub");
        assertThatThrownBy(() -> service.detail("아직-없는-글")).isInstanceOf(RestApiException.class);
    }

    private WhatIsContent content() {
        return new WhatIsContent("AI 역량검사는 무엇을 평가하나요?", "AI 역량검사 평가 기준",
                "평가 기준과 준비법을 설명합니다.", List.of("AI 역량검사"), "# AI 역량검사는 무엇을 평가하나요?\n본문",
                List.of(new WhatIsContent.Faq("무엇을 보나요?", "행동과 수행 결과를 봅니다.",
                        List.of(new WhatIsContent.Source("공식 안내", "https://example.org/guide")))),
                List.of(new WhatIsContent.Source("공식 안내", "https://example.org/guide")));
    }
}
