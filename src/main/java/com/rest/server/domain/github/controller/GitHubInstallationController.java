package com.rest.server.domain.github.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.service.GitHubInstallationService;
import com.rest.server.domain.github.service.GitHubInstallationService.PendingOnboarding;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.user.service.CurrentUserService;
import com.rest.server.domain.user.service.OnboardingService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class GitHubInstallationController {

    private final CurrentUserService currentUserService;
    private final OnboardingService onboardingService;
    private final GitHubInstallationService gitHubInstallationService;
    private final GitHubConnectionRepository gitHubConnectionRepository;
    private final OAuth2AuthorizedClientRepository authorizedClientRepository;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @GetMapping("/api/github/installations/callback")
    public void completeInstallation(
            Authentication authentication,
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestParam("installation_id") Long installationId,
            @RequestParam String state,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        User user;
        GitHubConnection githubConnection;
        try {
            user = currentUser(principal);
            githubConnection = gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(user.getId())
                    .orElseThrow(() -> new RestApiException(GithubErrorCode.NOT_FOUND_GITHUB_USER));
        } catch (RestApiException exception) {
            response.sendRedirect(frontendUrl + "/login?error=github-installation");
            return;
        }

        OAuth2AuthorizedClient authorizedClient = authorizedClientRepository.loadAuthorizedClient(
                "github", authentication, request);
        if (authorizedClient == null) {
            response.sendRedirect(frontendUrl + "/login?error=github-installation");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(frontendUrl + "/onboarding/repository?error=github-installation");
            return;
        }

        try {
            PendingOnboarding pendingOnboarding = gitHubInstallationService.verifyAndConsume(
                    session,
                    state,
                    user,
                    githubConnection,
                    installationId,
                    authorizedClient.getAccessToken().getTokenValue());
            onboardingService.complete(user, installationId, pendingOnboarding);
            response.sendRedirect(frontendUrl + "/study");
        } catch (RestApiException exception) {
            response.sendRedirect(frontendUrl + "/onboarding/repository?error=github-installation");
        }
    }

    private User currentUser(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }
        return currentUserService.getRequiredUser(principal.userId());
    }
}
