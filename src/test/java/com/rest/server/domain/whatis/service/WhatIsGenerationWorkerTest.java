package com.rest.server.domain.whatis.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsContent;
import com.rest.server.domain.whatis.dto.response.WhatIsResearchSource;
import com.rest.server.domain.whatis.entity.WhatIsGenerationPhase;

class WhatIsGenerationWorkerTest {
    private final WhatIsArticleService articles = mock(WhatIsArticleService.class);
    private final WhatIsGenerationClient client = mock(WhatIsGenerationClient.class);
    private final WhatIsContentValidator validator = mock(WhatIsContentValidator.class);
    private final WhatIsGenerationWorker worker = new WhatIsGenerationWorker(articles, client, validator);
    private final ObjectMapper mapper = new ObjectMapper();
    private final List<WhatIsResearchSource> sources = List.of(
            new WhatIsResearchSource("S1", "공식 안내", "https://example.org/guide"));
    private WhatIsArticleService.Generation generation;

    @BeforeEach
    void setUp() {
        generation = researchGeneration(null);
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
    }

    @Test
    void startsResearchBeforeAnyArticleGeneration() throws Exception {
        when(client.createResearch(generation)).thenReturn(mapper.readTree("{\"id\":\"resp_research\",\"status\":\"queued\"}"));

        worker.poll();

        verify(articles).attachResearch(generation, "resp_research", "gpt-5.6-terra");
        verify(client, never()).createArticle(any(), anyString(), any());
    }

    @Test
    void startsArticleOnlyAfterServerExtractsResearchCatalog() throws Exception {
        generation = researchGeneration("resp_research");
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
        var researchResponse = mapper.readTree("{\"status\":\"completed\"}");
        when(client.retrieve("resp_research")).thenReturn(researchResponse);
        when(validator.extractResearchSources(researchResponse)).thenReturn(sources);
        when(validator.extractResearchBrief(researchResponse)).thenReturn("조사 결과");
        when(client.createArticle(generation, "조사 결과", sources))
                .thenReturn(mapper.readTree("{\"id\":\"resp_article\",\"status\":\"queued\"}"));

        worker.poll();

        verify(articles).attachArticle(generation, "resp_article", sources, "gpt-5.6-terra");
        verify(articles, never()).publish(any(), any());
    }

    @Test
    void publishesOnlyValidatedArticleUsingStoredCatalog() throws Exception {
        generation = articleGeneration("resp_article");
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
        var response = mapper.readTree("{\"status\":\"completed\"}");
        var content = mock(WhatIsContent.class);
        when(client.retrieve("resp_article")).thenReturn(response);
        when(validator.parseArticle(response, sources)).thenReturn(content);

        worker.poll();

        verify(articles).publish(generation, content);
        verify(client, never()).createResearch(any());
    }

    @Test
    void keepsPendingArticleWithoutStartingAnotherRequest() throws Exception {
        generation = articleGeneration("resp_article");
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
        when(client.retrieve("resp_article")).thenReturn(mapper.readTree("{\"status\":\"in_progress\"}"));

        worker.poll();

        verify(client, never()).createResearch(any());
        verify(client, never()).createArticle(any(), anyString(), any());
        verify(articles, never()).publish(any(), any());
    }

    @Test
    void failsUnknownCitationWithoutPublishing() throws Exception {
        generation = articleGeneration("resp_article");
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
        var response = mapper.readTree("{\"status\":\"completed\"}");
        when(client.retrieve("resp_article")).thenReturn(response);
        when(validator.parseArticle(response, sources)).thenThrow(new IllegalArgumentException("조사 출처 목록에 없는 인용 ID가 포함되어 있습니다."));

        worker.poll();

        verify(articles).fail(generation, "조사 출처 목록에 없는 인용 ID가 포함되어 있습니다.");
        verify(articles, never()).publish(any(), any());
    }

    @Test
    void timesOutWithoutSendingAnotherRequest() {
        generation = new WhatIsArticleService.Generation(2L, "토픽", WhatIsGenerationPhase.RESEARCH, "resp_research",
                List.of(), Instant.now().minusSeconds(1801));
        when(articles.pendingGenerations()).thenReturn(List.of(generation));

        worker.poll();

        verify(articles).fail(eq(generation), contains("초과"));
        verifyNoInteractions(client, validator);
    }

    private WhatIsArticleService.Generation researchGeneration(String responseId) {
        return new WhatIsArticleService.Generation(2L, "평가 항목과 준비 방법", WhatIsGenerationPhase.RESEARCH,
                responseId, List.of(), Instant.now());
    }

    private WhatIsArticleService.Generation articleGeneration(String responseId) {
        return new WhatIsArticleService.Generation(2L, "평가 항목과 준비 방법", WhatIsGenerationPhase.ARTICLE,
                responseId, sources, Instant.now());
    }
}
