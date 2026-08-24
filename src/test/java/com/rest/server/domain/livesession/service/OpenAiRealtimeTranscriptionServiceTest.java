package com.rest.server.domain.livesession.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OpenAiRealtimeTranscriptionServiceTest {

    @Test
    void createsTranscriptionClientSecretBeforeSendingSdpOffer() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        OpenAiRealtimeTranscriptionService service = new OpenAiRealtimeTranscriptionService(
                restClientBuilder,
                "https://api.openai.com",
                "test-key");

        server.expect(requestTo("https://api.openai.com/v1/realtime/client_secrets"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(request -> {
                    String body = ((MockClientHttpRequest) request).getBodyAsString();
                    assertThat(request.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
                    assertThat(request.getHeaders().getFirst("Authorization")).isEqualTo("Bearer test-key");
                    assertThat(body)
                            .contains("\"type\": \"transcription\"")
                            .contains("\"model\": \"gpt-live-transcribe\"")
                            .contains("\"turn_detection\": null")
                            .doesNotContain("server_vad");
                })
                .andRespond(withSuccess("{\"value\":\"ephemeral-key\"}", MediaType.APPLICATION_JSON));

        server.expect(requestTo("https://api.openai.com/v1/realtime/calls"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(request -> {
                    String body = ((MockClientHttpRequest) request).getBodyAsString();
                    assertThat(request.getHeaders().getContentType())
                            .isEqualTo(MediaType.valueOf("application/sdp"));
                    assertThat(request.getHeaders().getFirst("Authorization"))
                            .isEqualTo("Bearer ephemeral-key");
                    assertThat(body).isEqualTo("offer-sdp");
                })
                .andRespond(withSuccess("answer-sdp", MediaType.TEXT_PLAIN));

        assertThat(service.createSession("offer-sdp")).isEqualTo("answer-sdp");
        server.verify();
    }
}
