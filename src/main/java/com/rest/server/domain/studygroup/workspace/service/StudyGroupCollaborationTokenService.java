package com.rest.server.domain.studygroup.workspace.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class StudyGroupCollaborationTokenService {

    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    @Value("${app.collaboration.token-secret}")
    private String tokenSecret;

    public String createToken(
            Long userId,
            Long studyGroupId,
            String resourceType,
            Long resourceId,
            String access) {
        long expiresAt = Instant.now().plusSeconds(60).getEpochSecond();
        String payload = "%d:%d:%s:%d:%s:%d".formatted(
                userId, studyGroupId, resourceType, resourceId, access, expiresAt);
        String encodedPayload = URL_ENCODER.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encodedPayload + "." + URL_ENCODER.encodeToString(sign(encodedPayload));
    }

    private byte[] sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(tokenSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            throw new IllegalStateException("협업 토큰을 생성할 수 없습니다.", exception);
        }
    }
}
