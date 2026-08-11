package com.rest.server.domain.auth.entity;

import java.io.Serializable;

public record ExternalIdentity(
        OAuthProvider provider,
        String subject,
        String email,
        String displayName,
        String avatarUrl) implements Serializable {
}
