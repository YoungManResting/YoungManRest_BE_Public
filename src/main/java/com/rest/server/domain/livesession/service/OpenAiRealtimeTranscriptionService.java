package com.rest.server.domain.livesession.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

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
        String boundary = "----OpenAIFormBoundary" + UUID.randomUUID();
        byte[] body = createMultipartBody(boundary, sdp);

        try {
            return restClient.post()
                    .uri("/v1/realtime/calls")
                    .contentType(MediaType.parseMediaType("multipart/form-data; boundary=" + boundary))
                    .body(body)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException exception) {
            throw new RestApiException(LiveSessionErrorCode.TRANSCRIPTION_UNAVAILABLE);
        }
    }

    private byte[] createMultipartBody(String boundary, String sdp) {
        return ("--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"sdp\"\r\n\r\n"
                + sdp + "\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"session\"\r\n\r\n"
                + SESSION_CONFIG + "\r\n"
                + "--" + boundary + "--\r\n")
                .getBytes(StandardCharsets.UTF_8);
    }
}
