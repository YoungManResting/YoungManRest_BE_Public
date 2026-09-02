package com.rest.server.domain.github.service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.global.exception.RestApiException;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class GitHubApiClient {

    private static final String ACCEPT = "application/vnd.github+json";
    private static final String API_VERSION = "2022-11-28";

    private final RestClient restClient;
    private final GitHubAppJwtService jwtService;
    public GitHubApiClient(
            RestClient.Builder restClientBuilder,
            GitHubAppJwtService jwtService,
            @Value("${app.github.api-base-url}") String apiBaseUrl) {
        this.restClient = restClientBuilder.baseUrl(apiBaseUrl).build();
        this.jwtService = jwtService;
    }

    public GitHubInstallation getInstallation(Long installationId) {
        try {
            JsonNode response = restClient.get()
                    .uri("/app/installations/{installationId}", installationId)
                    .headers(headers -> apiHeaders(headers, jwtService.createToken()))
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null || response.path("id").asLong() != installationId) {
                throw new RestApiException(GithubErrorCode.GITHUB_APP_INSTALLATION_VERIFICATION_FAILED);
            }
            JsonNode account = response.path("account");
            return new GitHubInstallation(
                    response.path("id").asLong(),
                    account.path("id").asLong(),
                    account.path("login").asText(),
                    account.path("avatar_url").asText(null),
                    response.path("target_type").asText());
        } catch (RestClientResponseException exception) {
            throw new RestApiException(GithubErrorCode.GITHUB_APP_INSTALLATION_VERIFICATION_FAILED);
        }
    }

    public String createInstallationAccessToken(Long installationId) {
        try {
            JsonNode response = restClient.post()
                    .uri("/app/installations/{installationId}/access_tokens", installationId)
                    .headers(headers -> apiHeaders(headers, jwtService.createToken()))
                    .retrieve()
                    .body(JsonNode.class);
            String token = response == null ? "" : response.path("token").asText();
            if (token.isBlank()) {
                throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
            }
            return token;
        } catch (RestClientResponseException exception) {
            throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
        }
    }

    public void deleteInstallation(Long installationId) {
        try {
            restClient.delete()
                    .uri("/app/installations/{installationId}", installationId)
                    .headers(headers -> apiHeaders(headers, jwtService.createToken()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                log.info("GitHub installation was already removed: installationId={}", installationId);
                return;
            }
            log.warn("GitHub installation deletion failed: installationId={}, status={}", installationId,
                    exception.getStatusCode());
            throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
        }
    }

    public String createRepositoryAccessToken(Long installationId, Long repositoryId) {
        try {
            JsonNode response = restClient.post()
                    .uri("/app/installations/{installationId}/access_tokens", installationId)
                    .headers(headers -> apiHeaders(headers, jwtService.createToken()))
                    .body(Map.of(
                            "repository_ids", List.of(repositoryId),
                            "permissions", Map.of("contents", "write")))
                    .retrieve()
                    .body(JsonNode.class);
            String token = response == null ? "" : response.path("token").asText();
            if (token.isBlank()) {
                throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
            }
            return token;
        } catch (RestClientResponseException exception) {
            throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
        }
    }

    public List<GitHubRepository> listRepositories(String installationToken) {
        try {
            List<GitHubRepository> repositories = new ArrayList<>();
            int page = 1;
            int totalCount;
            do {
                int requestedPage = page;
                JsonNode response = restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/installation/repositories")
                                .queryParam("per_page", 100)
                                .queryParam("page", requestedPage)
                                .build())
                        .headers(headers -> apiHeaders(headers, installationToken))
                        .retrieve()
                        .body(JsonNode.class);
                if (response == null || !response.path("repositories").isArray()) {
                    throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
                }
                totalCount = response.path("total_count").asInt();
                for (JsonNode repository : response.path("repositories")) {
                    repositories.add(repositoryFrom(repository));
                }
                page++;
            } while (repositories.size() < totalCount);
            return repositories;
        } catch (RestClientResponseException exception) {
            log.warn("GitHub repository listing failed: status={}", exception.getStatusCode());
            throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
        }
    }

    public GitHubCommit putFile(
            String installationToken,
            GitHubRepository repository,
            String path,
            String content,
            String message) {
        try {
            String sha = findFileSha(installationToken, repository, path);
            Map<String, Object> body = new HashMap<>();
            body.put("message", message);
            body.put("content", Base64.getEncoder().encodeToString(content.getBytes(StandardCharsets.UTF_8)));
            body.put("branch", repository.defaultBranch());
            if (sha != null) {
                body.put("sha", sha);
            }
            JsonNode response = restClient.put()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{owner}/{repository}/contents/")
                            .path(path)
                            .build(repository.owner(), repository.name()))
                    .headers(headers -> apiHeaders(headers, installationToken))
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null || response.path("commit").path("html_url").asText().isBlank()) {
                throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
            }
            return new GitHubCommit(path, response.path("commit").path("html_url").asText());
        } catch (RestClientResponseException exception) {
            throw new RestApiException(GithubErrorCode.GITHUB_API_FAILED);
        }
    }

    private String findFileSha(String installationToken, GitHubRepository repository, String path) {
        try {
            JsonNode response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{owner}/{repository}/contents/")
                            .path(path)
                            .queryParam("ref", repository.defaultBranch())
                            .build(repository.owner(), repository.name()))
                    .headers(headers -> apiHeaders(headers, installationToken))
                    .retrieve()
                    .body(JsonNode.class);
            String sha = response == null ? "" : response.path("sha").asText();
            return sha.isBlank() ? null : sha;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                return null;
            }
            throw exception;
        }
    }

    private GitHubRepository repositoryFrom(JsonNode repository) {
        return new GitHubRepository(
                repository.path("id").asLong(),
                repository.path("owner").path("login").asText(),
                repository.path("name").asText(),
                repository.path("html_url").asText(),
                repository.path("default_branch").asText("main"),
                repository.path("private").asBoolean() ? "private" : "public");
    }

    private void apiHeaders(HttpHeaders headers, String token) {
        headers.setBearerAuth(token);
        headers.set(HttpHeaders.ACCEPT, ACCEPT);
        headers.set("X-GitHub-Api-Version", API_VERSION);
    }

    public record GitHubInstallation(
            Long id,
            Long accountId,
            String accountLogin,
            String accountAvatarUrl,
            String targetType) {
    }

    public record GitHubRepository(
            Long id,
            String owner,
            String name,
            String htmlUrl,
            String defaultBranch,
            String visibility) {
    }

    public record GitHubCommit(String path, String htmlUrl) {
    }
}
