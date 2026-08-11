package com.rest.server.domain.auth.service;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.auth.exception.MobileAuthErrorCode;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpSession;

@Service
public class MobileAuthService {

    public static final String LOGIN_REQUEST_SESSION_KEY = "mobile-login-request";

    private static final Duration CODE_TTL = Duration.ofMinutes(1);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final List<String> redirectUris;

    public MobileAuthService(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            @Value("${app.mobile.redirect-uris}") List<String> redirectUris) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.redirectUris = List.copyOf(redirectUris);
    }

    public void begin(HttpSession session, String state, String codeChallenge, String redirectUri) {
        if (!validToken(state) || !validToken(codeChallenge) || !redirectUris.contains(redirectUri)) {
            throw new RestApiException(MobileAuthErrorCode.INVALID_MOBILE_AUTH_REQUEST);
        }
        session.setAttribute(
                LOGIN_REQUEST_SESSION_KEY,
                new MobileLoginRequest(state, codeChallenge, redirectUri));
    }

    public String issueCode(HttpSession session, Long userId) {
        Object value = session.getAttribute(LOGIN_REQUEST_SESSION_KEY);
        if (!(value instanceof MobileLoginRequest loginRequest)) {
            throw new RestApiException(MobileAuthErrorCode.INVALID_MOBILE_AUTH_REQUEST);
        }

        String code = randomToken();
        MobileCode mobileCode = new MobileCode(
                userId,
                loginRequest.state(),
                loginRequest.codeChallenge());
        try {
            redisTemplate.opsForValue().set(
                    redisKey(code),
                    objectMapper.writeValueAsString(mobileCode),
                    CODE_TTL);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize mobile login code", exception);
        }
        session.removeAttribute(LOGIN_REQUEST_SESSION_KEY);

        return UriComponentsBuilder.fromUriString(loginRequest.redirectUri())
                .queryParam("code", code)
                .queryParam("state", loginRequest.state())
                .build(true)
                .toUriString();
    }

    public String failureRedirect(HttpSession session) {
        Object value = session.getAttribute(LOGIN_REQUEST_SESSION_KEY);
        if (!(value instanceof MobileLoginRequest loginRequest)) {
            return null;
        }
        session.removeAttribute(LOGIN_REQUEST_SESSION_KEY);
        return UriComponentsBuilder.fromUriString(loginRequest.redirectUri())
                .queryParam("error", "oauth-login")
                .queryParam("state", loginRequest.state())
                .build(true)
                .toUriString();
    }

    public Long consumeCode(String code, String state, String codeVerifier) {
        if (!validToken(code) || !validToken(state) || !validToken(codeVerifier)) {
            throw invalidCode();
        }
        String encoded = redisTemplate.opsForValue().getAndDelete(redisKey(code));
        if (encoded == null) {
            throw invalidCode();
        }

        try {
            MobileCode mobileCode = objectMapper.readValue(encoded, MobileCode.class);
            if (!MessageDigest.isEqual(
                    mobileCode.state().getBytes(StandardCharsets.UTF_8),
                    state.getBytes(StandardCharsets.UTF_8))
                    || !MessageDigest.isEqual(
                            mobileCode.codeChallenge().getBytes(StandardCharsets.UTF_8),
                            codeChallenge(codeVerifier).getBytes(StandardCharsets.UTF_8))) {
                throw invalidCode();
            }
            return mobileCode.userId();
        } catch (JsonProcessingException exception) {
            throw invalidCode();
        }
    }

    private boolean validToken(String value) {
        return value != null && value.length() >= 32 && value.length() <= 128
                && value.matches("^[A-Za-z0-9_-]+$");
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String redisKey(String code) {
        return "mobile-auth:code:" + codeChallenge(code);
    }

    private String codeChallenge(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private RestApiException invalidCode() {
        return new RestApiException(MobileAuthErrorCode.INVALID_MOBILE_AUTH_CODE);
    }

    public record MobileLoginRequest(
            String state,
            String codeChallenge,
            String redirectUri) implements Serializable {
    }

    private record MobileCode(Long userId, String state, String codeChallenge) {
    }
}
