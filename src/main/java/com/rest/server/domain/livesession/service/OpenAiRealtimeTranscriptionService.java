package com.rest.server.domain.livesession.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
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
                  "turn_detection": {
                    "type": "server_vad",
                    "threshold": 0.5,
                    "prefix_padding_ms": 300,
                    "silence_duration_ms": 500
                  }
                }
              }
            }
            """;

    private final RestClient restClient;

    public OpenAiRealtimeTranscriptionService(
            RestClient.Builder restClientBuilder,
            @Value("${app.openai.base-url}") String baseUrl,
            @Value("${app.openai.api-key}") String apiKey) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
    }

    public String createSession(String sdp) {
        HttpHeaders sdpHeaders = new HttpHeaders();
        sdpHeaders.setContentType(MediaType.valueOf("application/sdp"));
        HttpHeaders sessionHeaders = new HttpHeaders();
        sessionHeaders.setContentType(MediaType.APPLICATION_JSON);

        MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
        parts.add("sdp", new HttpEntity<>(sdp, sdpHeaders));
        parts.add("session", new HttpEntity<>(SESSION_CONFIG, sessionHeaders));

        try {
            return restClient.post()
                    .uri("/v1/realtime/calls")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(parts)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException exception) {
            throw new RestApiException(LiveSessionErrorCode.TRANSCRIPTION_UNAVAILABLE);
        }
    }
}
