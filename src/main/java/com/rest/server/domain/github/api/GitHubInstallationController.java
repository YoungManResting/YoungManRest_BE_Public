package com.rest.server.domain.github.api;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.github.application.GitHubInstallationService;
import com.rest.server.domain.github.application.GitHubInstallationService.PendingOnboarding;
import com.rest.server.domain.user.application.CurrentUserService;
import com.rest.server.domain.user.application.OnboardingService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.GithubErrorCode;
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
    private final OAuth2AuthorizedClientRepository authorizedClientRepository;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @GetMapping("/api/github/installations/callback")
    public void completeInstallation(
            Authentication authentication,
            @RequestParam("installation_id") Long installationId,
            @RequestParam String state,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        User user;
        try {
            user = currentUser(authentication);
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
                    installationId,
                    authorizedClient.getAccessToken().getTokenValue());
            onboardingService.complete(user, installationId, pendingOnboarding);
            response.sendRedirect(frontendUrl + "/study");
        } catch (RestApiException exception) {
            response.sendRedirect(frontendUrl + "/onboarding/repository?error=github-installation");
        }
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User principal)) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }
        return currentUserService.getRequiredUser(principal);
    }
}
