package com.rest.server.domain.github.service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.rest.server.domain.github.service.GitHubApiClient.CreatedRepository;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.user.dto.request.OnboardingRequest;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpSession;

@Service
public class GitHubInstallationService {

    private static final String INSTALLATION_REQUEST_SESSION_KEY = "github-installation-request";

    private final GitHubApiClient gitHubApiClient;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.github.install-url}")
    private String installUrl;

    public GitHubInstallationService(GitHubApiClient gitHubApiClient) {
        this.gitHubApiClient = gitHubApiClient;
    }

    public OnboardingStartResponse begin(
            HttpSession session,
            User user,
            OnboardingRequest request) {
        String state = randomState();
        InstallationRequest installationRequest = new InstallationRequest(
                state,
                user.getId(),
                request.nickname());
        session.setAttribute(
                INSTALLATION_REQUEST_SESSION_KEY,
                installationRequest);

        URI location = UriComponentsBuilder.fromUriString(installUrl)
                .path("/permissions")
                .queryParam("state", state)
                .queryParam("suggested_target_id", user.getGithubUserId())
                .build()
                .encode()
                .toUri();
        return new OnboardingStartResponse(location.toString());
    }

    public PendingOnboarding verifyAndConsume(
            HttpSession session,
            String state,
            User user,
            Long installationId,
            String accessToken) {
        Object sessionValue = session.getAttribute(INSTALLATION_REQUEST_SESSION_KEY);
        if (!(sessionValue instanceof InstallationRequest installationRequest)
                || !MessageDigest.isEqual(
                        installationRequest.state().getBytes(StandardCharsets.UTF_8),
                        state.getBytes(StandardCharsets.UTF_8))
                || !installationRequest.userId().equals(user.getId())) {
            throw new RestApiException(GithubErrorCode.GITHUB_APP_INSTALLATION_VERIFICATION_FAILED);
        }

        Long verifiedInstallationId = gitHubApiClient.findPersonalInstallationId(accessToken, user.getGithubLogin());
        if (!installationId.equals(verifiedInstallationId)) {
            throw new RestApiException(GithubErrorCode.GITHUB_APP_INSTALLATION_VERIFICATION_FAILED);
        }

        CreatedRepository repository = gitHubApiClient.findSingleAccessibleRepository(
                accessToken,
                verifiedInstallationId);
        if (repository == null) {
            throw new RestApiException(GithubErrorCode.GITHUB_APP_INSTALLATION_VERIFICATION_FAILED);
        }

        session.removeAttribute(INSTALLATION_REQUEST_SESSION_KEY);
        return new PendingOnboarding(
                installationRequest.nickname(),
                repository.id(),
                repository.name(),
                repository.htmlUrl(),
                repository.visibility(),
                repository.defaultBranch());
    }

    private String randomState() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private record InstallationRequest(String state, Long userId, String nickname) {
    }

    public record PendingOnboarding(
            String nickname,
            Long repositoryId,
            String repositoryName,
            String repositoryUrl,
            String repositoryVisibility,
            String repositoryDefaultBranch) {
    }
}
