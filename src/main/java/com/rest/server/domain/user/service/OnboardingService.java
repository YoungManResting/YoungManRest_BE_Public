package com.rest.server.domain.user.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.github.service.GitHubInstallationService;
import com.rest.server.domain.github.service.GitHubInstallationService.PendingOnboarding;
import com.rest.server.domain.user.dto.request.OnboardingRequest;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final UserRepository userRepository;
    private final GitHubInstallationService gitHubInstallationService;

    public OnboardingStartResponse start(
            User user,
            OnboardingRequest request,
            HttpSession session) {
        return gitHubInstallationService.begin(session, user, request);
    }

    @Transactional
    public CurrentUserResponse complete(User user, Long installationId, PendingOnboarding pendingOnboarding) {
        if (user.hasCompletedOnboarding()) {
            return CurrentUserResponse.from(user);
        }

        user.updateGitHubInstallationId(installationId);
        user.completeOnboarding(
                pendingOnboarding.nickname(),
                pendingOnboarding.repositoryId(),
                pendingOnboarding.repositoryName(),
                pendingOnboarding.repositoryUrl(),
                pendingOnboarding.repositoryVisibility(),
                pendingOnboarding.repositoryDefaultBranch());
        userRepository.save(user);
        return CurrentUserResponse.from(user);
    }
}
