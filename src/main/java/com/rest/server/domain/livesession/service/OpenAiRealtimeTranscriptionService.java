package com.rest.server.domain.livesession.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.rest.server.domain.livesession.exception.LiveSessionErrorCode;
import com.rest.server.global.exception.RestApiException;

@Service
public class OpenAiRealtimeTranscriptionService {

    private static final String SESSION_CONFIG = """
            {
              "type": "transcription",
              "audio": {
                "input": {
                  "transcription": {
                    "model": "gpt-live-transcribe",
                    "languages": ["ko"],
                    "delay": "low",
                    "prompt": "한국어 라이브 발표 내용입니다."
                  },
                  "turn_detection": null
                }
              }
            }
            """;

    private final RestClient restClient;

    public OpenAiRealtimeTranscriptionService(
            RestClient.Builder restClientBuilder,
            @Value("${spring.ai.openai.base-url}") String baseUrl,
            @Value("${spring.ai.openai.api-key}") String apiKey) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
    }

    public String createSession(String sdp) {
        try {
            ClientSecretResponse clientSecret = restClient.post()
                    .uri("/v1/realtime/client_secrets")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"session\":" + SESSION_CONFIG + "}")
                    .retrieve()
                    .body(ClientSecretResponse.class);
            if (clientSecret == null || clientSecret.value() == null || clientSecret.value().isBlank()) {
                throw new RestApiException(LiveSessionErrorCode.TRANSCRIPTION_UNAVAILABLE);
            }

            return restClient.post()
                    .uri("/v1/realtime/calls")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + clientSecret.value())
                    .contentType(MediaType.valueOf("application/sdp"))
                    .body(sdp)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException exception) {
            throw new RestApiException(LiveSessionErrorCode.TRANSCRIPTION_UNAVAILABLE);
        }
    }

    private record ClientSecretResponse(String value) {
    }
}
