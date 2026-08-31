package com.rest.server.domain.admin.dto.response;

import java.time.Instant;

import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.user.entity.User;

public record AdminUserResponse(
        Long userId,
        String nickname,
        OAuthProvider oauthProvider,
        Instant createdAt,
        Instant lastActiveAt) {

    public static AdminUserResponse from(User user, OAuthProvider oauthProvider) {
        return new AdminUserResponse(
                user.getId(),
                user.getNickname(),
                oauthProvider,
                user.getCreatedAt(),
                user.getLastActiveAt());
    }
}
