package com.rest.server.domain.whatis.service;

import java.time.Duration;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class WhatIsTranslationWorker {
    private final WhatIsTranslationService translations;
    private final WhatIsGenerationClient client;
    private final WhatIsTranslationContent content;

    @Scheduled(fixedDelay = 5000)
    public void poll() {
        for (Long id : translations.workIds()) {
            var work = translations.claim(id);
            if (work == null) continue;
            try {
                if (Duration.between(work.startedAt(), Instant.now()).toMinutes() >= 30) {
                    translations.fail(work, "번역 시간이 초과되었습니다. 다시 시도해 주세요.");
                    continue;
                }
                if (work.submit()) {
                    var response = client.createTranslation(work, content.input(work.source()));
                    translations.attach(work, response == null ? "" : response.path("id").asText(), WhatIsGenerationClient.MODEL);
                    continue;
                }
                if (work.responseId() == null) {
                    // An uncertain POST must not be sent again automatically after a process restart.
                    if (Duration.between(work.startedAt(), Instant.now()).toMinutes() >= 2) {
                        translations.fail(work, "번역 요청 ID를 복구할 수 없습니다. 다시 시도해 주세요.");
                    }
                    continue;
                }
                var response = client.retrieve(work.responseId());
                String status = response == null ? "" : response.path("status").asText();
                if ("queued".equals(status) || "in_progress".equals(status)) continue;
                if (!"completed".equals(status)) {
                    translations.fail(work, "번역이 완료되지 않았습니다. 다시 시도해 주세요.");
                    continue;
                }
                var result = content.parse(response, work.source());
                translations.publish(work, result.content(), result.slug());
            } catch (RestClientResponseException e) {
                int code = e.getStatusCode().value();
                if (work.responseId() != null && (code == 429 || code >= 500)) continue;
                translations.fail(work, "번역 API 요청에 실패했습니다 (HTTP " + code + ").");
            } catch (IllegalArgumentException e) {
                translations.fail(work, e.getMessage());
            } catch (Exception e) {
                translations.fail(work, "번역 처리에 실패했습니다. 다시 시도해 주세요.");
                log.warn("What Is translation {} failed: {}", id, e.getClass().getSimpleName());
            }
        }
    }
}
