package com.rest.server.domain.github.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import org.junit.jupiter.api.Test;

import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.global.exception.RestApiException;

class GitHubAppJwtServiceTest {

    @Test
    void signsAShortLivedAppJwtWithTheConfiguredAppId() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
                        .encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";
        Clock clock = Clock.fixed(Instant.parse("2026-09-02T00:00:00Z"), ZoneOffset.UTC);
        GitHubAppJwtService service = new GitHubAppJwtService("12345", pem, clock);

        String token = service.createToken();

        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3);
        String payload = new String(
                Base64.getUrlDecoder().decode(parts[1]),
                StandardCharsets.UTF_8);
        assertThat(payload)
                .contains("\"iss\":\"12345\"")
                .contains("\"iat\":1788307140")
                .contains("\"exp\":1788307740");
        Signature verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(keyPair.getPublic());
        verifier.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII));
        assertThat(verifier.verify(Base64.getUrlDecoder().decode(parts[2]))).isTrue();
    }

    @Test
    void rejectsMissingGitHubAppCredentials() {
        GitHubAppJwtService service = new GitHubAppJwtService("", "", Clock.systemUTC());

        assertThatThrownBy(service::createToken)
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(GithubErrorCode.GITHUB_APP_NOT_CONFIGURED);
    }
}
