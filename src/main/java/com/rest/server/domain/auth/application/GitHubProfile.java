package com.rest.server.domain.auth.application;

public record GitHubProfile(
        Long id,
        String login,
        String avatarUrl,
        String email) {
}
