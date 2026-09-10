package com.rest.server.domain.aicompetency.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rest.server.domain.aicompetency.dto.response.AiCommunitySnapshot.Ticket;

@Service
public class AiCommunityTicketService {
    private final String webSocketUrl;
    private final String tokenSecret;

    public AiCommunityTicketService(
            @Value("${app.collaboration.websocket-url}") String webSocketUrl,
            @Value("${app.collaboration.token-secret}") String tokenSecret) {
        this.webSocketUrl = webSocketUrl;
        this.tokenSecret = tokenSecret;
    }

    @Transactional(readOnly = true)
    public Ticket create() {
        var encoder = Base64.getUrlEncoder().withoutPadding();
        String payload = encoder.encodeToString(("ai-competency:read:" +
                Instant.now().plusSeconds(60).getEpochSecond()).getBytes(StandardCharsets.UTF_8));
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(tokenSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return new Ticket(webSocketUrl, "ai-competency-1",
                    payload + "." + encoder.encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8))));
        } catch (java.security.GeneralSecurityException exception) {
            throw new IllegalStateException("실시간 연결 토큰을 생성할 수 없습니다.", exception);
        }
    }
}

