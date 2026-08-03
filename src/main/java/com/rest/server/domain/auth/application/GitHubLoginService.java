package com.rest.server.domain.auth.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.github.application.GitHubApiClient;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GitHubLoginService {

    private final UserRepository userRepository;
    private final GitHubApiClient gitHubApiClient;

    @Transactional
    public User signIn(GitHubProfile profile, String accessToken) {
        Long installationId = gitHubApiClient.findPersonalInstallationId(accessToken, profile.login());

        return userRepository.findByGithubUserIdAndDeletedAtIsNull(profile.id())
                .map(user -> {
                    user.updateGitHubProfile(
                            profile.login(),
                            profile.avatarUrl(),
                            profile.email(),
                            installationId);
                    return user;
                })
                .orElseGet(() -> {
                    User user = User.create(
                            null,
                            profile.id(),
                            profile.login(),
                            profile.avatarUrl(),
                            profile.email());
                    user.updateGitHubProfile(
                            profile.login(),
                            profile.avatarUrl(),
                            profile.email(),
                            installationId);
                    return userRepository.save(user);
                });
    }
}
