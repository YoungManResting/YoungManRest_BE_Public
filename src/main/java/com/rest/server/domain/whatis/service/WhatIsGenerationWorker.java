package com.rest.server.domain.whatis.service;

import java.time.Duration;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class WhatIsGenerationWorker {
    private final WhatIsArticleService articles;
    private final WhatIsGenerationClient client;
    private final WhatIsContentValidator validator;

    @Scheduled(fixedDelay = 5000)
    public void poll() {
        for (var generation : articles.pendingGenerations()) {
            try {
                if (Duration.between(generation.startedAt(), Instant.now()).toMinutes() >= 30) {
                    articles.fail(generation, "생성 시간이 초과되었습니다. 다시 시도해 주세요.");
                    continue;
                }
                if (generation.responseId() == null) {
                    JsonNode response = client.create(generation);
                    String id = response == null ? "" : response.path("id").asText();
                    if (id.isBlank()) throw new IllegalArgumentException("생성 요청 ID를 받지 못했습니다.");
                    articles.attach(generation, id, WhatIsGenerationClient.MODEL);
                    continue;
                }
                JsonNode response = client.retrieve(generation.responseId());
                String status = response == null ? "" : response.path("status").asText();
                if ("queued".equals(status) || "in_progress".equals(status)) continue;
                if ("completed".equals(status)) {
                    articles.publish(generation, validator.parse(response));
                } else {
                    articles.fail(generation, "생성이 완료되지 않았습니다 (" + status + "). 다시 시도해 주세요.");
                }
            } catch (RestClientResponseException e) {
                int code = e.getStatusCode().value();
                // Retrieving an existing response is safe to retry on the next polling cycle.
                if (generation.responseId() != null && (code == 429 || code >= 500)) continue;
                articles.fail(generation, "OpenAI 요청에 실패했습니다 (HTTP " + code + ").");
                log.warn("What Is generation {} HTTP {}", generation.id(), code);
            } catch (IllegalArgumentException e) {
                articles.fail(generation, e.getMessage());
            } catch (Exception e) {
                articles.fail(generation, "게시글 생성 처리에 실패했습니다. 다시 시도해 주세요.");
                log.warn("What Is generation {} failed: {}", generation.id(), e.getClass().getSimpleName());
            }
        }
    }
}
