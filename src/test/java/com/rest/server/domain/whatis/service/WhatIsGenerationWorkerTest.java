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

class WhatIsGenerationWorkerTest {
    private final WhatIsArticleService articles = mock(WhatIsArticleService.class);
    private final WhatIsGenerationClient client = mock(WhatIsGenerationClient.class);
    private final WhatIsContentValidator validator = mock(WhatIsContentValidator.class);
    private final WhatIsGenerationWorker worker = new WhatIsGenerationWorker(articles, client, validator);
    private final ObjectMapper mapper = new ObjectMapper();
    private WhatIsArticleService.Generation generation;

    @BeforeEach
    void setUp() {
        generation = new WhatIsArticleService.Generation(2L, "평가 항목과 준비 방법", "resp_test", Instant.now());
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
    }

    @Test
    void attachesCreatedResponseForLaterPolling() throws Exception {
        generation = new WhatIsArticleService.Generation(2L, "평가 항목과 준비 방법", null, Instant.now());
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
        when(client.create(generation)).thenReturn(mapper.readTree("{\"id\":\"resp_new\",\"status\":\"queued\"}"));
        worker.poll();
        verify(articles).attach(generation, "resp_new", "gpt-5.6-terra");
        verify(articles, never()).publish(any(), any());
    }

    @Test
    void publishesOnlyValidatedCompletedResponse() throws Exception {
        var response = mapper.readTree("{\"status\":\"completed\"}");
        var content = mock(WhatIsContent.class);
        when(client.retrieve("resp_test")).thenReturn(response);
        when(validator.parse(response)).thenReturn(content);
        worker.poll();
        verify(articles).publish(generation, content);
    }

    @Test
    void keepsPendingResponseWithoutStartingAnotherRequest() throws Exception {
        when(client.retrieve("resp_test")).thenReturn(mapper.readTree("{\"status\":\"in_progress\"}"));
        worker.poll();
        verify(client, never()).create(any());
        verify(articles, never()).publish(any(), any());
        verify(articles, never()).fail(any(), any());
    }

    @Test
    void failsContentThatDoesNotPassValidation() throws Exception {
        var response = mapper.readTree("{\"status\":\"completed\"}");
        when(client.retrieve("resp_test")).thenReturn(response);
        when(validator.parse(response)).thenThrow(new IllegalArgumentException("웹 검색 근거가 없습니다."));
        worker.poll();
        verify(articles).fail(generation, "웹 검색 근거가 없습니다.");
        verify(articles, never()).publish(any(), any());
    }

    @Test
    void failsTerminalIncompleteResponse() throws Exception {
        when(client.retrieve("resp_test")).thenReturn(mapper.readTree("{\"status\":\"incomplete\"}"));
        worker.poll();
        verify(articles).fail(eq(generation), contains("incomplete"));
        verifyNoInteractions(validator);
    }

    @Test
    void timesOutWithoutSendingAnotherRequest() {
        generation = new WhatIsArticleService.Generation(2L, "토픽", "resp_test", Instant.now().minusSeconds(1801));
        when(articles.pendingGenerations()).thenReturn(List.of(generation));
        worker.poll();
        verify(articles).fail(eq(generation), contains("초과"));
        verifyNoInteractions(client, validator);
    }
}
