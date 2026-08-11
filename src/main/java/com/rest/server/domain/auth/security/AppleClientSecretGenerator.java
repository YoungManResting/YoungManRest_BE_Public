package com.rest.server.domain.auth.security;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.ECPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

@Component
public class AppleClientSecretGenerator {

    private final String teamId;
    private final String keyId;
    private final String privateKeyBase64;

    public AppleClientSecretGenerator(
            @Value("${app.apple.team-id}") String teamId,
            @Value("${app.apple.key-id}") String keyId,
            @Value("${app.apple.private-key-base64}") String privateKeyBase64) {
        this.teamId = teamId;
        this.keyId = keyId;
        this.privateKeyBase64 = privateKeyBase64;
    }

    public String generate(String clientId) {
        validateConfiguration();
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(teamId)
                .subject(clientId)
                .audience("https://appleid.apple.com")
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(300)))
                .build();
        SignedJWT clientSecret = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.ES256).keyID(keyId).build(),
                claims);
        try {
            clientSecret.sign(new ECDSASigner(readPrivateKey()));
            return clientSecret.serialize();
        } catch (JOSEException exception) {
            throw new IllegalStateException("Apple client secret 생성에 실패했습니다.", exception);
        }
    }

    private ECPrivateKey readPrivateKey() {
        try {
            byte[] decoded = Base64.getDecoder().decode(privateKeyBase64);
            String decodedText = new String(decoded, StandardCharsets.UTF_8);
            if (decodedText.contains("BEGIN PRIVATE KEY")) {
                String pemBody = decodedText
                        .replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", "");
                decoded = Base64.getDecoder().decode(pemBody);
            }
            return (ECPrivateKey) KeyFactory.getInstance("EC")
                    .generatePrivate(new PKCS8EncodedKeySpec(decoded));
        } catch (Exception exception) {
            throw new IllegalStateException("Apple private key를 읽을 수 없습니다.", exception);
        }
    }

    private void validateConfiguration() {
        if (teamId.isBlank() || keyId.isBlank() || privateKeyBase64.isBlank()) {
            throw new IllegalStateException("APPLE_TEAM_ID, APPLE_KEY_ID, APPLE_PRIVATE_KEY_BASE64가 필요합니다.");
        }
    }
}
