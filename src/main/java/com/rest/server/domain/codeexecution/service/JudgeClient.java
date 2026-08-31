package com.rest.server.domain.codeexecution.service;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.net.http.HttpClient;
import java.security.KeyStore;
import java.util.Base64;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.rest.server.domain.codeexecution.dto.request.CodeExecutionRequest;
import com.rest.server.domain.codeexecution.entity.CodeExecutionStatus;

@Component
public class JudgeClient {

    private final RestClient restClient;
    private final String token;

    public JudgeClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.judge.base-url}") String baseUrl,
            @Value("${app.judge.token}") String token,
            @Value("${app.judge.client-key-store-base64:}") String clientKeyStoreBase64,
            @Value("${app.judge.client-key-store-password:}") String clientKeyStorePassword) {
        if (baseUrl.isBlank()) {
            throw new IllegalStateException("Judge base URL is required");
        }
        if (token.isBlank()) {
            throw new IllegalStateException("Judge token is required");
        }

        ClientHttpRequestFactory requestFactory = createRequestFactory(clientKeyStoreBase64, clientKeyStorePassword);
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
        this.token = token;
    }

    private ClientHttpRequestFactory createRequestFactory(String clientKeyStoreBase64, String clientKeyStorePassword) {
        if (clientKeyStoreBase64.isBlank()) {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(Duration.ofSeconds(2));
            requestFactory.setReadTimeout(Duration.ofSeconds(15));
            return requestFactory;
        }

        try {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            char[] password = clientKeyStorePassword.toCharArray();
            keyStore.load(new ByteArrayInputStream(Base64.getDecoder().decode(clientKeyStoreBase64)), password);

            KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            keyManagerFactory.init(keyStore, password);

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(keyManagerFactory.getKeyManagers(), null, null);
            HttpClient httpClient = HttpClient.newBuilder()
                    .sslContext(sslContext)
                    .connectTimeout(Duration.ofSeconds(2))
                    .build();
            JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
            requestFactory.setReadTimeout(Duration.ofSeconds(15));
            return requestFactory;
        } catch (Exception exception) {
            throw new IllegalStateException("Judge client certificate could not be loaded", exception);
        }
    }

    public JudgeResult execute(CodeExecutionRequest request) {
        try {
            JudgeResult result = restClient.post()
                    .uri("/execute")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(new JudgeRequest(request.language(), request.sourceCode(), request.standardInput()))
                    .retrieve()
                    .body(JudgeResult.class);
            return result == null ? JudgeResult.systemError() : result.sanitized();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 429) {
                throw new JudgeCapacityExceededException();
            }
            return JudgeResult.systemError();
        } catch (RestClientException | IllegalArgumentException exception) {
            return JudgeResult.systemError();
        }
    }

    private record JudgeRequest(
            com.rest.server.domain.codeexecution.entity.CodeExecutionLanguage language,
            String sourceCode,
            String standardInput) {
    }

    public record JudgeResult(
            CodeExecutionStatus status,
            String stdout,
            String stderr,
            Integer exitCode,
            Long durationMs,
            boolean outputTruncated) {
        private static final int MAX_OUTPUT_CHARACTERS = 64 * 1024;
        private static final String GENERIC_ERROR = "코드를 실행하지 못했습니다. 잠시 후 다시 시도해 주세요.";

        static JudgeResult systemError() {
            return new JudgeResult(CodeExecutionStatus.SYSTEM_ERROR, "", GENERIC_ERROR, null, null, false);
        }

        JudgeResult sanitized() {
            if (status == null || status == CodeExecutionStatus.RUNNING || durationMs != null && durationMs < 0) {
                return systemError();
            }
            if (status == CodeExecutionStatus.SYSTEM_ERROR) {
                return systemError();
            }

            String safeStdout = sanitize(stdout);
            String safeStderr = sanitize(stderr)
                    .replaceAll("(?:/[^\\s:]+)+/(Main\\.(?:py|java))", "$1");
            boolean truncated = outputTruncated;
            if (safeStdout.length() + safeStderr.length() > MAX_OUTPUT_CHARACTERS) {
                int stdoutLength = Math.min(safeStdout.length(), MAX_OUTPUT_CHARACTERS);
                safeStdout = safeStdout.substring(0, stdoutLength);
                int remaining = MAX_OUTPUT_CHARACTERS - stdoutLength;
                safeStderr = safeStderr.substring(0, Math.min(safeStderr.length(), remaining));
                truncated = true;
            }
            return new JudgeResult(status, safeStdout, safeStderr, exitCode, durationMs, truncated);
        }

        private static String sanitize(String output) {
            if (output == null) {
                return "";
            }
            return output.replace("\u0000", "").replaceAll("\\x1B\\[[0-?]*[ -/]*[@-~]", "");
        }
    }
}
