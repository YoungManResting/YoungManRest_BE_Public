package com.rest.server.domain.user.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.service.GitHubInstallationService;
import com.rest.server.domain.github.service.GitHubInstallationService.PendingOnboarding;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final UserRepository userRepository;
    private final GitHubConnectionRepository gitHubConnectionRepository;
    private final GitHubInstallationService gitHubInstallationService;

    @Transactional(readOnly = true)
    public OnboardingStartResponse start(User user, HttpSession session) {
        GitHubConnection connection = requiredGitHubConnection(user.getId());
        return gitHubInstallationService.begin(session, user, connection);
    }

    @Transactional
    public CurrentUserResponse complete(User user, Long installationId, PendingOnboarding pendingOnboarding) {
        GitHubConnection connection = requiredGitHubConnection(user.getId());
        if (!user.hasCompletedOnboarding()) {
            connection.completeOnboarding(
                    installationId,
                    pendingOnboarding.repositoryId(),
                    pendingOnboarding.repositoryName(),
                    pendingOnboarding.repositoryUrl(),
                    pendingOnboarding.repositoryVisibility(),
                    pendingOnboarding.repositoryDefaultBranch());
            user.completeOnboarding();
            userRepository.save(user);
            gitHubConnectionRepository.save(connection);
        }
        return CurrentUserResponse.from(user, connection);
    }

    private GitHubConnection requiredGitHubConnection(Long userId) {
        return gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(GithubErrorCode.NOT_FOUND_GITHUB_USER));
    }
}
