package com.rest.server.domain.github.controller;

import java.io.IOException;
import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.extern.slf4j.Slf4j;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.github.dto.request.GitHubInstallationStartRequest;
import com.rest.server.domain.github.dto.request.GitHubRepositorySelectionRequest;
import com.rest.server.domain.github.dto.request.GitHubSourcePushRequest;
import com.rest.server.domain.github.dto.response.GitHubSourcePushResponse;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubRepository;
import com.rest.server.domain.github.service.GitHubInstallationService;
import com.rest.server.domain.github.service.GitHubInstallationService.InstallationCompletion;
import com.rest.server.domain.github.service.GitHubSourceCodeService;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.service.CurrentUserService;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Slf4j
public class GitHubInstallationController {

    private final CurrentUserService currentUserService;
    private final GitHubInstallationService gitHubInstallationService;
    private final GitHubSourceCodeService gitHubSourceCodeService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @PostMapping("/api/github/installations")
    public OnboardingStartResponse startInstallation(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid GitHubInstallationStartRequest request,
            HttpServletRequest servletRequest) {
        User user = currentUserService.getRequiredUser(requireUserId(principal));
        return gitHubInstallationService.begin(
                servletRequest.getSession(true),
                user,
                request.returnTo());
    }

    @GetMapping("/api/github/installations/callback")
    public void completeInstallation(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestParam("installation_id") Long installationId,
            @RequestParam String state,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        try {
            User user = currentUserService.getRequiredUser(requireUserId(principal));
            InstallationCompletion completion = gitHubInstallationService.complete(
                    request.getSession(false),
                    state,
                    user,
                    installationId);
            response.sendRedirect(redirectUrl(
                    completion.returnTo(),
                    completion.repositorySelectionRequired() ? "repository-selection" : "connected"));
        } catch (RestApiException exception) {
            GithubErrorCode errorCode = (GithubErrorCode) exception.getErrorCode();
            log.warn("GitHub App installation callback failed: installationId={}, errorCode={}",
                    installationId, errorCode);
            String status = errorCode == GithubErrorCode.GITHUB_REPOSITORY_SELECTION_REQUIRED
                    ? "repository-selection"
                    : errorCode.name().toLowerCase();
            response.sendRedirect(redirectUrl("/onboarding/repository", status));
        } catch (RuntimeException exception) {
            log.error("GitHub App installation callback failed unexpectedly: installationId={}",
                    installationId, exception);
            response.sendRedirect(redirectUrl("/onboarding/repository", "error"));
        }
    }

    @GetMapping("/api/github/repositories")
    public List<GitHubRepository> listRepositories(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return gitHubInstallationService.listAvailableRepositories(requireUserId(principal));
    }

    @PostMapping("/api/github/repositories/selection")
    public void selectRepository(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid GitHubRepositorySelectionRequest request) {
        gitHubInstallationService.selectRepository(requireUserId(principal), request.repositoryId());
    }

    @DeleteMapping("/api/github/connection")
    public void disconnect(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        gitHubInstallationService.disconnect(requireUserId(principal));
    }

    @PostMapping("/api/study-groups/{studyGroupId}/source-codes/{sourceCodeId}/github-push")
    public GitHubSourcePushResponse pushSourceCode(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long studyGroupId,
            @PathVariable Long sourceCodeId,
            @RequestBody @Valid GitHubSourcePushRequest request) {
        return gitHubSourceCodeService.push(
                requireUserId(principal),
                studyGroupId,
                sourceCodeId,
                request.repositoryId(),
                request.content(),
                request.commitMessage());
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }

    private String redirectUrl(String returnTo, String status) {
        URI baseUri = URI.create(frontendUrl.endsWith("/") ? frontendUrl : frontendUrl + "/");
        URI target = baseUri.resolve(returnTo.startsWith("/") ? returnTo.substring(1) : returnTo);
        return UriComponentsBuilder.fromUri(target)
                .replaceQueryParam("github", status)
                .build()
                .encode()
                .toUriString();
    }
}
