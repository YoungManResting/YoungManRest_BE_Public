package com.rest.server.domain.aicompetency.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class AiCommunityBroadcastClientTest {
    @Test
    void sendsOnlyAfterCommitWithoutAnHttp2Upgrade() throws Exception {
        var received = new AtomicReference<String>();
        var upgrade = new AtomicReference<String>();
        var suppliedSecret = new AtomicReference<String>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/internal/realtime/ai-competency/events", exchange -> {
            upgrade.set(exchange.getRequestHeaders().getFirst("Upgrade"));
            suppliedSecret.set(exchange.getRequestHeaders().getFirst("X-Collaboration-Secret"));
            received.set(new String(exchange.getRequestBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(upgrade.get() == null ? 204 : 405, -1);
            exchange.close();
        });
        server.start();
        TransactionSynchronizationManager.initSynchronization();
        try {
            var mapper = new ObjectMapper().findAndRegisterModules()
                    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            var client = new AiCommunityBroadcastClient(mapper,
                    "http://127.0.0.1:" + server.getAddress().getPort(), "test-secret");
            client.afterCommit("chat.message.created", "chat-message:1", Instant.parse("2026-09-10T00:00:00Z"),
                    Map.of("id", 1));
            assertThat(received.get()).isNull();
            TransactionSynchronizationManager.getSynchronizations().forEach(sync -> sync.afterCommit());
            assertThat(upgrade.get()).isNull();
            assertThat(suppliedSecret.get()).isEqualTo("test-secret");
            var envelope = mapper.readTree(received.get());
            assertThat(envelope.path("version").asInt()).isEqualTo(1);
            assertThat(envelope.path("eventId").asText()).isEqualTo("chat-message:1");
            assertThat(envelope.path("occurredAt").asText()).isEqualTo("2026-09-10T00:00:00Z");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
            server.stop(0);
        }
    }
}
