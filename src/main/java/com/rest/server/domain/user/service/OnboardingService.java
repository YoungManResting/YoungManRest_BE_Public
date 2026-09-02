package com.rest.server.domain.user.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.github.service.GitHubInstallationService;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final GitHubInstallationService gitHubInstallationService;

    @Transactional(readOnly = true)
    public OnboardingStartResponse start(User user, HttpSession session) {
        return gitHubInstallationService.begin(
                session,
                user,
                "/onboarding/repository");
    }
}
