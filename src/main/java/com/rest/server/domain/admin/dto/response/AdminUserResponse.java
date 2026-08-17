package com.rest.server.domain.admin.dto.response;

import java.time.Instant;

import com.rest.server.domain.user.entity.User;

public record AdminUserResponse(
        Long userId,
        String nickname,
        Instant createdAt,
        Instant lastActiveAt) {

    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getNickname(),
                user.getCreatedAt(),
                user.getLastActiveAt());
    }
}
