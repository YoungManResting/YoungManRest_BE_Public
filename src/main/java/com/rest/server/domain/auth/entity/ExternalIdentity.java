package com.rest.server.domain.auth.entity;

import java.io.Serializable;

public record ExternalIdentity(
        OAuthProvider provider,
        String subject,
        String email,
        boolean emailVerified,
        String displayName,
        String avatarUrl) implements Serializable {
}
