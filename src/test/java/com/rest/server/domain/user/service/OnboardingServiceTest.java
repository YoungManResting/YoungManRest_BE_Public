package com.rest.server.domain.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.auth.entity.ExternalIdentity;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.service.GitHubInstallationService;
import com.rest.server.domain.github.service.GitHubInstallationService.PendingOnboarding;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    GitHubConnectionRepository gitHubConnectionRepository;

    @Mock
    GitHubInstallationService gitHubInstallationService;

    @InjectMocks
    OnboardingService onboardingService;

    @Test
    void startsInstallationBeforeSelectingRepository() {
        User user = User.create("쉬는개발자");
        GitHubConnection connection = githubConnection(user);
        org.mockito.Mockito.when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(user.getId()))
                .thenReturn(Optional.of(connection));
        org.mockito.Mockito.when(gitHubInstallationService.begin(any(), any(), any()))
                .thenReturn(new OnboardingStartResponse("https://github.com/apps/rested/installations/new/permissions"));

        OnboardingStartResponse response = onboardingService.start(user, null);

        assertThat(response.installationUrl()).contains("installations/new/permissions");
        verify(gitHubInstallationService).begin(null, user, connection);
    }

    @Test
    void completesOnboardingOnlyAfterInstallationIsVerified() {
        User user = User.create("쉬는개발자");
        GitHubConnection connection = githubConnection(user);
        org.mockito.Mockito.when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(user.getId()))
                .thenReturn(Optional.of(connection));
        PendingOnboarding pendingOnboarding = new PendingOnboarding(
                10L,
                "algorithm-study",
                "https://github.com/resting-dev/algorithm-study",
                "private",
                "main");

        CurrentUserResponse response = onboardingService.complete(user, 55L, pendingOnboarding);

        assertThat(response.repository().name()).isEqualTo("algorithm-study");
        assertThat(response.onboardingCompleted()).isTrue();
        verify(userRepository).save(user);
        verify(gitHubConnectionRepository).save(connection);
    }

    private GitHubConnection githubConnection(User user) {
        return GitHubConnection.create(
                user,
                new ExternalIdentity(
                        OAuthProvider.GITHUB,
                        "1",
                        null,
                        false,
                        "resting-dev",
                        null));
    }
}
