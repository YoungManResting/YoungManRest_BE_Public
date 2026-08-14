package com.rest.server.domain.file.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class CollaborationTokenServiceTest {

    @Test
    void createsTokenWithResourceAndAccessClaims() {
        CollaborationTokenService service = new CollaborationTokenService();
        ReflectionTestUtils.setField(service, "tokenSecret", "token-secret");

        String token = service.createToken(1L, 10L, "source", 20L, "read");

        String encodedPayload = token.substring(0, token.indexOf('.'));
        String payload = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
        assertThat(payload).startsWith("1:10:source:20:read:");
    }
}
