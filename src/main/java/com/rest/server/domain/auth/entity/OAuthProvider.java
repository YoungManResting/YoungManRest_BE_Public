package com.rest.server.domain.auth.entity;

public enum OAuthProvider {
    GOOGLE,
    APPLE,
    GITHUB;

    public static OAuthProvider fromRegistrationId(String registrationId) {
        return valueOf(registrationId.toUpperCase());
    }
}
