package com.rest.server.domain.github.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.util.UriComponentsBuilder;

import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubInstallation;
import com.rest.server.domain.github.service.GitHubApiClient.GitHubRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class GitHubInstallationServiceTest {

    @Mock
    private GitHubApiClient gitHubApiClient;

    @Mock
    private GitHubConnectionRepository gitHubConnectionRepository;

    @Mock
    private User user;

    private GitHubInstallationService service;

    @BeforeEach
    void setUp() {
        service = new GitHubInstallationService(
                gitHubApiClient,
                gitHubConnectionRepository,
                "https://github.com/apps/young-man-rest/installations/new");
    }

    @Test
    void connectsTheSingleRepositorySelectedDuringInstallation() {
        MockHttpSession session = new MockHttpSession();
        when(user.getId()).thenReturn(7L);
        String state = startAndGetState(session, "/study/10?tab=github");
        GitHubInstallation installation = new GitHubInstallation(
                101L, 202L, "octocat", "https://avatars.example/octocat", "User");
        when(gitHubApiClient.getInstallation(101L)).thenReturn(installation);
        when(gitHubConnectionRepository.findByGithubInstallationIdAndDeletedAtIsNull(101L))
                .thenReturn(Optional.empty());
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(7L))
                .thenReturn(Optional.empty());

        var completion = service.complete(session, state, user, 101L);

        assertThat(completion.returnTo()).isEqualTo("/study/10?tab=github");
        ArgumentCaptor<GitHubConnection> connectionCaptor = ArgumentCaptor.forClass(GitHubConnection.class);
        verify(gitHubConnectionRepository).save(connectionCaptor.capture());
        GitHubConnection connection = connectionCaptor.getValue();
        assertThat(connection.getGithubInstallationId()).isEqualTo(101L);
        assertThat(connection.getGithubLogin()).isEqualTo("octocat");
        assertThat(connection.getRepositoryId()).isNull();
        assertThat(connection.getRepositoryName()).isNull();
        assertThat(connection.isGithubAppConnected()).isTrue();
    }

    @Test
    void keepsTheInstallationConnectedWhenMoreThanOneRepositoryIsAvailable() {
        MockHttpSession session = new MockHttpSession();
        when(user.getId()).thenReturn(7L);
        String state = startAndGetState(session, "/study/10?tab=github");
        GitHubInstallation installation = new GitHubInstallation(
                101L, 202L, "octocat", "https://avatars.example/octocat", "User");
        when(gitHubApiClient.getInstallation(101L)).thenReturn(installation);
        when(gitHubConnectionRepository.findByGithubInstallationIdAndDeletedAtIsNull(101L))
                .thenReturn(Optional.empty());
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(7L))
                .thenReturn(Optional.empty());

        var completion = service.complete(session, state, user, 101L);

        assertThat(completion.repositorySelectionRequired()).isFalse();
        verify(gitHubConnectionRepository).save(any());
    }

    @Test
    void rejectsACallbackWithTheWrongStateBeforeCallingGitHub() {
        MockHttpSession session = new MockHttpSession();
        when(user.getId()).thenReturn(7L);
        startAndGetState(session, "/study/10");

        assertThatThrownBy(() -> service.complete(session, "attacker-state", user, 101L))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(GithubErrorCode.GITHUB_APP_INSTALLATION_VERIFICATION_FAILED);
        verify(gitHubApiClient, never()).getInstallation(any());
    }

    @Test
    void rejectsStartingAnotherInstallationForTheSameUser() {
        GitHubConnection connection = org.mockito.Mockito.mock(GitHubConnection.class);
        when(user.getId()).thenReturn(7L);
        when(connection.isGithubAppConnected()).thenReturn(true);
        when(connection.getGithubInstallationId()).thenReturn(101L);
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(7L))
                .thenReturn(Optional.of(connection));

        assertThatThrownBy(() -> service.begin(new MockHttpSession(), user, "/study/10"))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(GithubErrorCode.GITHUB_APP_ALREADY_CONNECTED);
    }

    @Test
    void rejectsAnInstallationAlreadyConnectedToAnotherUser() {
        MockHttpSession session = new MockHttpSession();
        User otherUser = org.mockito.Mockito.mock(User.class);
        GitHubConnection otherConnection = org.mockito.Mockito.mock(GitHubConnection.class);
        when(user.getId()).thenReturn(7L);
        when(otherUser.getId()).thenReturn(8L);
        when(otherConnection.getUser()).thenReturn(otherUser);
        String state = startAndGetState(session, "/study/10");
        when(gitHubApiClient.getInstallation(101L))
                .thenReturn(new GitHubInstallation(101L, 202L, "octocat", null, "User"));
        when(gitHubConnectionRepository.findByGithubInstallationIdAndDeletedAtIsNull(101L))
                .thenReturn(Optional.of(otherConnection));

        assertThatThrownBy(() -> service.complete(session, state, user, 101L))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(GithubErrorCode.GITHUB_APP_INSTALLATION_CONFLICT);
        verify(gitHubConnectionRepository, never()).save(any());
    }

    private String startAndGetState(
            MockHttpSession session,
            String returnTo) {
        String installationUrl = service.begin(session, user, returnTo).installationUrl();
        return UriComponentsBuilder.fromUriString(installationUrl)
                .build()
                .getQueryParams()
                .getFirst("state");
    }
}
