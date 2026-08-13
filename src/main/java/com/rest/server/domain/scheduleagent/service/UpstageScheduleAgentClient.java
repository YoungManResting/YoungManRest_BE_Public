package com.rest.server.domain.scheduleagent.service;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.rest.server.domain.scheduleagent.exception.ScheduleAgentErrorCode;
import com.rest.server.global.exception.RestApiException;

@Component
public class UpstageScheduleAgentClient {

    private final RestClient restClient;
    private final String apiKey;

    public UpstageScheduleAgentClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.upstage.base-url}") String baseUrl,
            @Value("${app.upstage.api-key}") String apiKey) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
        this.apiKey = apiKey;
    }

    public String complete(List<ChatMessage> messages) {
        try {
            ChatResponse response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(new ChatRequest("solar-pro4", messages, 1_024, 0.2, "none"))
                    .retrieve()
                    .body(ChatResponse.class);
            String content = response == null
                    || response.choices() == null
                    || response.choices().isEmpty()
                    || response.choices().getFirst().message() == null
                    ? null
                    : response.choices().getFirst().message().content();
            if (content == null || content.isBlank()) {
                throw new RestApiException(ScheduleAgentErrorCode.UNAVAILABLE);
            }
            return content.trim();
        } catch (RestApiException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new RestApiException(ScheduleAgentErrorCode.UNAVAILABLE);
        }
    }

    public record ChatMessage(String role, String content) {
    }

    private record ChatRequest(
            String model,
            List<ChatMessage> messages,
            int max_tokens,
            double temperature,
            String reasoning_effort) {
    }

    private record ChatResponse(List<Choice> choices) {
    }

    private record Choice(ChatMessage message) {
    }
}
