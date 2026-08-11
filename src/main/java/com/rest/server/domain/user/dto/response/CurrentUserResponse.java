package com.rest.server.domain.user.dto.response;

import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.user.entity.User;

public record CurrentUserResponse(
        boolean authenticated,
        boolean registrationPending,
        Long userId,
        String nickname,
        boolean isAdmin,
        boolean adsEnabled,
        OAuthProvider oauthProvider,
        String githubLogin,
        String githubAvatarUrl,
        boolean onboardingCompleted,
        RepositoryResponse repository) {

    public static CurrentUserResponse unauthenticated() {
        return new CurrentUserResponse(false, false, null, null, false, false, null, null, null, false, null);
    }

    public static CurrentUserResponse pendingRegistration() {
        return new CurrentUserResponse(false, true, null, null, false, false, null, null, null, false, null);
    }

    public static CurrentUserResponse from(
            User user,
            GitHubConnection githubConnection,
            OAuthProvider oauthProvider) {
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
                oauthProvider,
                githubConnection == null ? null : githubConnection.getGithubLogin(),
                githubConnection == null ? null : githubConnection.getGithubAvatarUrl(),
                githubConnection != null && githubConnection.getRepositoryId() != null,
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
