package com.rest.server.domain.whatis.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.whatis.dto.response.WhatIsResearchSource;
import com.rest.server.domain.whatis.entity.WhatIsGenerationPhase;
import com.sun.net.httpserver.HttpServer;

class WhatIsGenerationClientTest {
    @Test
    void separatesWebResearchFromSchemaConstrainedArticleWriting() throws Exception {
        var mapper = new ObjectMapper();
        var requests = new CopyOnWriteArrayList<JsonNode>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/responses", exchange -> {
            if (exchange.getRequestMethod().equals("POST")) requests.add(mapper.readTree(exchange.getRequestBody()));
            byte[] response = "{\"id\":\"resp_test\",\"status\":\"queued\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        try {
            var client = new WhatIsGenerationClient(mapper,
                    "http://127.0.0.1:" + server.getAddress().getPort(), "test-key");
            var research = new WhatIsArticleService.Generation(2L, "AI 역량검사 항목과 준비 방법",
                    WhatIsGenerationPhase.RESEARCH, null, List.of(), Instant.now());
            client.createResearch(research);
            var article = new WhatIsArticleService.Generation(2L, "AI 역량검사 항목과 준비 방법",
                    WhatIsGenerationPhase.ARTICLE, "resp_article",
                    List.of(new WhatIsResearchSource("S1", "공식 안내", "https://example.org/guide")), Instant.now());
            client.createArticle(article, "조사 결과", article.researchSources());

            JsonNode researchRequest = requests.get(0);
            assertThat(researchRequest.path("model").asText()).isEqualTo("gpt-5.6-terra");
            assertThat(researchRequest.path("tools").get(0).path("type").asText()).isEqualTo("web_search");
            assertThat(researchRequest.path("tool_choice").asText()).isEqualTo("required");
            assertThat(researchRequest.path("include").get(0).asText()).isEqualTo("web_search_call.action.sources");
            assertThat(researchRequest.path("reasoning").path("effort").asText()).isEqualTo("low");
            assertThat(researchRequest.path("max_output_tokens").asInt()).isEqualTo(4000);
            assertThat(researchRequest.path("prompt_cache_key").asText()).isEqualTo("what-is-research-v2");

            JsonNode articleRequest = requests.get(1);
            assertThat(articleRequest.has("previous_response_id")).isFalse();
            assertThat(articleRequest.has("tools")).isFalse();
            assertThat(articleRequest.path("prompt_cache_key").asText()).isEqualTo("what-is-article-v2");
            assertThat(articleRequest.path("text").path("format").path("strict").asBoolean()).isTrue();
            assertThat(articleRequest.path("text").path("format").path("schema").path("properties")
                    .has("references")).isFalse();
            assertThat(articleRequest.path("text").path("format").path("schema").path("properties")
                    .path("faqs").path("items").path("properties").has("citationIds")).isTrue();
            String instructions = articleRequest.path("input").get(0).path("content").asText();
            assertThat(instructions).contains("{{cite:S1}}", "Never emit raw URLs, Markdown links, footnotes",
                            "Use `$...$` for rendered inline math", "never place a literal `|` inside a table cell")
                    .doesNotContain("use descriptive Markdown links")
                    .hasSizeLessThan(5000);
            String articleInput = articleRequest.path("input").get(1).path("content").asText();
            assertThat(articleInput).contains("research_brief", "조사 결과", "source_catalog")
                    .doesNotContain("date_context");
        } finally {
            server.stop(0);
        }
    }
}
