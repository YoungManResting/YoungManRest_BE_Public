package com.rest.server.domain.auth.service;

public record GitHubProfile(
        Long id,
        String login,
        String avatarUrl,
        String email) {
}
