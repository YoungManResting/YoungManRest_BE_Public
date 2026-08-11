package com.rest.server.domain.user.dto.response;

import java.time.Instant;

import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.user.entity.User;

public record CurrentUserResponse(
        boolean authenticated,
        boolean registrationPending,
        Long userId,
        String nickname,
        boolean isAdmin,
        boolean adsEnabled,
        String githubLogin,
        String githubAvatarUrl,
        boolean onboardingCompleted,
        Instant onboardingCompletedAt,
        RepositoryResponse repository) {

    public static CurrentUserResponse unauthenticated() {
        return new CurrentUserResponse(false, false, null, null, false, false, null, null, false, null, null);
    }

    public static CurrentUserResponse pendingRegistration() {
        return new CurrentUserResponse(false, true, null, null, false, false, null, null, false, null, null);
    }

    public static CurrentUserResponse from(User user, GitHubConnection githubConnection) {
        RepositoryResponse repository = githubConnection == null || githubConnection.getRepositoryId() == null
                ? null
                : new RepositoryResponse(
                        githubConnection.getGithubLogin(),
                        githubConnection.getRepositoryName(),
                        githubConnection.getRepositoryUrl(),
                        githubConnection.getRepositoryDefaultBranch(),
                        githubConnection.getRepositoryVisibility());
        return new CurrentUserResponse(
                true,
                false,
                user.getId(),
                user.getNickname(),
                user.isAdmin(),
                user.isAdsEnabled(),
                githubConnection == null ? null : githubConnection.getGithubLogin(),
                githubConnection == null ? null : githubConnection.getGithubAvatarUrl(),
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
