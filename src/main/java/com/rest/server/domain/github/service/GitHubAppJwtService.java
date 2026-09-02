package com.rest.server.domain.github.service;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.global.exception.RestApiException;

@Component
public class GitHubAppJwtService {

    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final byte[] RSA_ALGORITHM_IDENTIFIER = {
            0x30, 0x0d,
            0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01,
            0x05, 0x00
    };

    private final String appId;
    private final String privateKeyValue;
    private final Clock clock;

    @Autowired
    public GitHubAppJwtService(
            @Value("${app.github.app-id:}") String appId,
            @Value("${app.github.private-key:}") String privateKeyValue) {
        this(appId, privateKeyValue, Clock.systemUTC());
    }

    GitHubAppJwtService(String appId, String privateKeyValue, Clock clock) {
        this.appId = appId;
        this.privateKeyValue = privateKeyValue;
        this.clock = clock;
    }

    public String createToken() {
        if (appId.isBlank() || privateKeyValue.isBlank()) {
            throw new RestApiException(GithubErrorCode.GITHUB_APP_NOT_CONFIGURED);
        }

        try {
            Instant now = clock.instant();
            String header = encode("{\"alg\":\"RS256\",\"typ\":\"JWT\"}");
            String payload = encode("{\"iat\":" + now.minusSeconds(60).getEpochSecond()
                    + ",\"exp\":" + now.plusSeconds(540).getEpochSecond()
                    + ",\"iss\":\"" + appId + "\"}");
            String signingInput = header + "." + payload;

            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(readPrivateKey());
            signature.update(signingInput.getBytes(StandardCharsets.US_ASCII));
            return signingInput + "." + URL_ENCODER.encodeToString(signature.sign());
        } catch (RestApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new RestApiException(GithubErrorCode.GITHUB_APP_NOT_CONFIGURED);
        }
    }

    private PrivateKey readPrivateKey() throws Exception {
        String normalized = privateKeyValue.replace("\\n", "\n").trim();
        boolean pkcs1 = normalized.contains("BEGIN RSA PRIVATE KEY");
        String base64 = normalized
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(base64);
        if (pkcs1) {
            keyBytes = wrapPkcs1InPkcs8(keyBytes);
        }
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
    }

    private byte[] wrapPkcs1InPkcs8(byte[] pkcs1) {
        byte[] version = { 0x02, 0x01, 0x00 };
        byte[] privateKey = der(0x04, pkcs1);
        byte[] body = concat(version, RSA_ALGORITHM_IDENTIFIER, privateKey);
        return der(0x30, body);
    }

    private byte[] der(int tag, byte[] value) {
        byte[] length = derLength(value.length);
        byte[] result = new byte[1 + length.length + value.length];
        result[0] = (byte) tag;
        System.arraycopy(length, 0, result, 1, length.length);
        System.arraycopy(value, 0, result, 1 + length.length, value.length);
        return result;
    }

    private byte[] derLength(int length) {
        if (length < 128) {
            return new byte[] { (byte) length };
        }
        int bytes = 0;
        int value = length;
        while (value > 0) {
            bytes++;
            value >>= 8;
        }
        byte[] result = new byte[bytes + 1];
        result[0] = (byte) (0x80 | bytes);
        for (int index = bytes; index > 0; index--) {
            result[index] = (byte) length;
            length >>= 8;
        }
        return result;
    }

    private byte[] concat(byte[]... values) {
        int length = 0;
        for (byte[] value : values) {
            length += value.length;
        }
        byte[] result = new byte[length];
        int offset = 0;
        for (byte[] value : values) {
            System.arraycopy(value, 0, result, offset, value.length);
            offset += value.length;
        }
        return result;
    }

    private String encode(String value) {
        return URL_ENCODER.encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
