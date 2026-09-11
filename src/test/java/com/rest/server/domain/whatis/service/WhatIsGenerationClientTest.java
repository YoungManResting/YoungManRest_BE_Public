package com.rest.server.domain.whatis.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

class WhatIsGenerationClientTest {
    @Test
    void sendsTerraBackgroundWebSearchAutoAndFullSkillThenRetrievesSameResponse() throws Exception {
        var mapper = new ObjectMapper();
        var request = new AtomicReference<JsonNode>();
        var query = new AtomicReference<String>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/responses", exchange -> {
            if (exchange.getRequestMethod().equals("POST")) {
                request.set(mapper.readTree(exchange.getRequestBody()));
            } else {
                query.set(exchange.getRequestURI().toString());
            }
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
            client.create(new WhatIsArticleService.Generation(2L, "AI 역량검사 항목과 준비 방법", null, Instant.now()));
            var body = request.get();
            assertThat(body.path("model").asText()).isEqualTo("gpt-5.6-terra");
            assertThat(body.path("background").asBoolean()).isTrue();
            assertThat(body.path("store").asBoolean()).isTrue();
            assertThat(body.path("tool_choice").asText()).isEqualTo("auto");
            assertThat(body.path("tools").get(0).path("type").asText()).isEqualTo("web_search");
            assertThat(body.path("include").get(0).asText()).isEqualTo("web_search_call.action.sources");
            assertThat(body.path("text").path("format").path("strict").asBoolean()).isTrue();
            assertThat(body.path("text").path("format").path("schema").path("additionalProperties").asBoolean()).isFalse();
            assertThat(body.path("input").get(0).path("content").asText())
                    .contains("# Korean Deep Explainer", "## Final quality gate", "not a mandatory article title");
            assertThat(body.path("input").get(1).path("content").asText()).contains("AI 역량검사 항목과 준비 방법");
            client.retrieve("resp_test");
            assertThat(query.get()).startsWith("/v1/responses/resp_test?")
                    .contains("web_search_call.action.sources");
        } finally {
            server.stop(0);
        }
    }
}
