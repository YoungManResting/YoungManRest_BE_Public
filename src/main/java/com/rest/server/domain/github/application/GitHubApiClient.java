package com.rest.server.domain.github.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;

@Component
public class GitHubApiClient {

    private final RestClient restClient;

    public GitHubApiClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.github.api-base-url}") String apiBaseUrl) {
        this.restClient = restClientBuilder.baseUrl(apiBaseUrl).build();
    }

    public Long findPersonalInstallationId(String accessToken, String githubLogin) {
        try {
            JsonNode response = restClient.get()
                    .uri("/user/installations")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null || !response.has("installations")) {
                return null;
            }

            for (JsonNode installation : response.get("installations")) {
                JsonNode account = installation.path("account");
                if (githubLogin.equalsIgnoreCase(account.path("login").asText())) {
                    return installation.path("id").asLong();
                }
            }
            return null;
        } catch (RestClientResponseException exception) {
            return null;
        }
    }

    public CreatedRepository findSingleAccessibleRepository(
            String accessToken,
            Long installationId) {
        try {
            JsonNode response = restClient.get()
                    .uri("/user/installations/{installationId}/repositories", installationId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null
                    || response.path("total_count").asInt() != 1
                    || !response.has("repositories")
                    || response.path("repositories").size() != 1) {
                return null;
            }

            JsonNode repository = response.path("repositories").get(0);
            return new CreatedRepository(
                    repository.path("id").asLong(),
                    repository.path("owner").path("login").asText(),
                    repository.path("name").asText(),
                    repository.path("html_url").asText(),
                    repository.path("default_branch").asText(),
                    repository.path("private").asBoolean() ? "private" : "public");
        } catch (RestClientResponseException exception) {
            return null;
        }
    }

    public record CreatedRepository(
            Long id,
            String owner,
            String name,
            String htmlUrl,
            String defaultBranch,
            String visibility) {
    }
}
