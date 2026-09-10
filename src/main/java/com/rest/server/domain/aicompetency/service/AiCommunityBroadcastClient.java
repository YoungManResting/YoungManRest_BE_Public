package com.rest.server.domain.aicompetency.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AiCommunityBroadcastClient {
    // Hocuspocus shares an HTTP/1.1 listener with WebSocket upgrades; do not send h2c upgrades.
    private final HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(1)).build();
    private final ObjectMapper mapper;
    private final URI endpoint;
    private final String secret;

    public AiCommunityBroadcastClient(ObjectMapper mapper,
            @Value("${app.collaboration.internal-origin}") String origin,
            @Value("${app.collaboration.internal-secret}") String secret) {
        this.mapper = mapper;
        this.endpoint = URI.create(origin.replaceAll("/+$", "") + "/internal/realtime/ai-competency/events");
        this.secret = secret;
    }

    public record Event(int version, String channel, String type, String eventId, Instant occurredAt, Object data) {}

    public void afterCommit(String type, String eventId, Instant occurredAt, Object data) {
        var event = new Event(1, "ai-competency", type, eventId, occurredAt, data);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                send(event);
            }
        });
    }

    private void send(Event event) {
        try {
            var request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(2))
                    .header("Content-Type", "application/json")
                    .header("X-Collaboration-Secret", secret)
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(event))).build();
            int status = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
            if (status != 204) log.warn("AI community broadcast failed: event={}, status={}", event.eventId(), status);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.warn("AI community broadcast interrupted: event={}", event.eventId());
        } catch (Exception exception) {
            log.warn("AI community broadcast failed: event={}, error={}", event.eventId(), exception.getClass().getSimpleName());
        }
    }
}
