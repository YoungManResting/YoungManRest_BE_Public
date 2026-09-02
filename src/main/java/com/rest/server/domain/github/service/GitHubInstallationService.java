package com.rest.server.domain.github.service;

import java.io.Serializable;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubInstallation;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubRepository;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpSession;

@Service
public class GitHubInstallationService {

    private static final String INSTALLATION_REQUEST_SESSION_KEY = "github-installation-request";
    private static final String DEFAULT_RETURN_TO = "/onboarding/repository";

    private final GitHubApiClient gitHubApiClient;
    private final GitHubConnectionRepository gitHubConnectionRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String installUrl;

    public GitHubInstallationService(
            GitHubApiClient gitHubApiClient,
            GitHubConnectionRepository gitHubConnectionRepository,
            @Value("${app.github.install-url}") String installUrl) {
        this.gitHubApiClient = gitHubApiClient;
        this.gitHubConnectionRepository = gitHubConnectionRepository;
        this.installUrl = installUrl;
    }

    @Transactional(readOnly = true)
    public OnboardingStartResponse begin(
            HttpSession session,
            User user,
            String requestedReturnTo) {
        assertUserHasNoActiveInstallation(user.getId());
        String state = randomState();
        String returnTo = safeReturnTo(requestedReturnTo);
        session.setAttribute(
                INSTALLATION_REQUEST_SESSION_KEY,
                new InstallationRequest(state, user.getId(), returnTo));

        URI location = UriComponentsBuilder.fromUriString(installUrl)
                .queryParam("state", state)
                .build()
                .encode()
                .toUri();
        return new OnboardingStartResponse(location.toString());
    }

    @Transactional
    public InstallationCompletion complete(
            HttpSession session,
            String state,
            User user,
            Long installationId) {
        InstallationRequest request = requiredRequest(session, state, user.getId());
        assertUserHasNoActiveInstallation(user.getId());
        GitHubInstallation installation = gitHubApiClient.getInstallation(installationId);
        assertInstallationAvailable(user.getId(), installationId);

        GitHubConnection connection = gitHubConnectionRepository
                .findByUserIdAndDeletedAtIsNull(user.getId())
                .orElseGet(() -> GitHubConnection.create(
                        user,
                        installation.accountId(),
                        installation.accountLogin(),
                        installation.accountAvatarUrl(),
                        installation.id()));
        connection.connectInstallation(
                installation.accountId(),
                installation.accountLogin(),
                installation.accountAvatarUrl(),
                installation.id());

        gitHubConnectionRepository.save(connection);
        session.removeAttribute(INSTALLATION_REQUEST_SESSION_KEY);
        return new InstallationCompletion(request.returnTo(), false);
    }

    @Transactional(readOnly = true)
    public List<GitHubRepository> listAvailableRepositories(Long userId) {
        return repositoriesFor(requiredInstallationConnection(userId));
    }

    @Transactional
    public void selectRepository(Long userId, Long repositoryId) {
        GitHubConnection connection = requiredInstallationConnection(userId);
        GitHubRepository repository = repositoriesFor(connection).stream()
                .filter(candidate -> candidate.id().equals(repositoryId))
                .findFirst()
                .orElseThrow(() -> new RestApiException(GithubErrorCode.GITHUB_REPOSITORY_NOT_FOUND));
        connectRepository(connection, repository);
    }

    @Transactional
    public void disconnect(Long userId) {
        gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(userId)
                .ifPresent(connection -> {
                    if (connection.getGithubInstallationId() != null) {
                        gitHubApiClient.deleteInstallation(connection.getGithubInstallationId());
                    }
                    connection.disconnect();
                });
    }

    private InstallationRequest requiredRequest(HttpSession session, String state, Long userId) {
        Object sessionValue = session.getAttribute(INSTALLATION_REQUEST_SESSION_KEY);
        if (!(sessionValue instanceof InstallationRequest request)
                || state == null
                || !MessageDigest.isEqual(
                        request.state().getBytes(StandardCharsets.UTF_8),
                        state.getBytes(StandardCharsets.UTF_8))
                || !request.userId().equals(userId)) {
            throw new RestApiException(GithubErrorCode.GITHUB_APP_INSTALLATION_VERIFICATION_FAILED);
        }
        return request;
    }

    private void assertInstallationAvailable(Long userId, Long installationId) {
        gitHubConnectionRepository.findByGithubInstallationIdAndDeletedAtIsNull(installationId)
                .filter(connection -> !connection.getUser().getId().equals(userId))
                .ifPresent(connection -> {
                    throw new RestApiException(GithubErrorCode.GITHUB_APP_INSTALLATION_CONFLICT);
                });
    }

    private void assertUserHasNoActiveInstallation(Long userId) {
        gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(userId)
                .filter(GitHubConnection::isGithubAppConnected)
                .filter(connection -> connection.getGithubInstallationId() != null)
                .ifPresent(connection -> {
                    throw new RestApiException(GithubErrorCode.GITHUB_APP_ALREADY_CONNECTED);
                });
    }

    private GitHubConnection requiredInstallationConnection(Long userId) {
        return gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(userId)
                .filter(GitHubConnection::isGithubAppConnected)
                .filter(connection -> connection.getGithubInstallationId() != null)
                .orElseThrow(() -> new RestApiException(GithubErrorCode.GITHUB_REPOSITORY_NOT_CONNECTED));
    }

    private List<GitHubRepository> repositoriesFor(GitHubConnection connection) {
        String installationToken = gitHubApiClient.createInstallationAccessToken(
                connection.getGithubInstallationId());
        return gitHubApiClient.listRepositories(installationToken);
    }

    private void connectRepository(GitHubConnection connection, GitHubRepository repository) {
        connection.connectRepository(
                repository.id(),
                repository.name(),
                repository.htmlUrl(),
                repository.visibility(),
                repository.defaultBranch());
    }

    private String safeReturnTo(String requestedReturnTo) {
        if (requestedReturnTo == null
                || !requestedReturnTo.startsWith("/")
                || requestedReturnTo.startsWith("//")
                || requestedReturnTo.contains("\r")
                || requestedReturnTo.contains("\n")) {
            return DEFAULT_RETURN_TO;
        }
        return requestedReturnTo;
    }

    private String randomState() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private record InstallationRequest(
            String state,
            Long userId,
            String returnTo) implements Serializable {
    }

    public record InstallationCompletion(String returnTo, boolean repositorySelectionRequired) {
    }
}
