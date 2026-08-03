package com.rest.server.domain.user.dto.response;

import java.time.Instant;

import com.rest.server.domain.user.entity.User;

public record CurrentUserResponse(
        boolean authenticated,
        Long userId,
        String nickname,
        String githubLogin,
        String githubAvatarUrl,
        boolean onboardingCompleted,
        Instant onboardingCompletedAt,
        RepositoryResponse repository) {

    public static CurrentUserResponse unauthenticated() {
        return new CurrentUserResponse(false, null, null, null, null, false, null, null);
    }

    public static CurrentUserResponse from(User user) {
        RepositoryResponse repository = user.getRepositoryId() == null
                ? null
                : new RepositoryResponse(
                        user.getGithubLogin(),
                        user.getRepositoryName(),
                        user.getRepositoryUrl(),
                        user.getRepositoryDefaultBranch(),
                        user.getRepositoryVisibility());
        return new CurrentUserResponse(
                true,
                user.getId(),
                user.getNickname(),
                user.getGithubLogin(),
                user.getGithubAvatarUrl(),
                user.hasCompletedOnboarding(),
                user.getOnboardingCompletedAt(),
                repository);
    }

    public record RepositoryResponse(
            String owner,
            String name,
            String url,
            String defaultBranch,
            String visibility) {
    }
}
