package com.rest.server.domain.user.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.github.application.GitHubInstallationService;
import com.rest.server.domain.github.application.GitHubInstallationService.PendingOnboarding;
import com.rest.server.domain.user.api.CurrentUserResponse;
import com.rest.server.domain.user.api.OnboardingRequest;
import com.rest.server.domain.user.api.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    GitHubInstallationService gitHubInstallationService;

    @InjectMocks
    OnboardingService onboardingService;

    @Test
    void startsInstallationBeforeSelectingRepository() {
        User user = User.create(null, 1L, "resting-dev", null, null);
        OnboardingRequest request = new OnboardingRequest("쉬는개발자");
        org.mockito.Mockito.when(gitHubInstallationService.begin(any(), any(), any()))
                .thenReturn(new OnboardingStartResponse("https://github.com/apps/rested/installations/new/permissions"));

        OnboardingStartResponse response = onboardingService.start(user, request, null);

        assertThat(response.installationUrl()).contains("installations/new/permissions");
        verify(gitHubInstallationService).begin(null, user, request);
    }

    @Test
    void completesOnboardingOnlyAfterInstallationIsVerified() {
        User user = User.create(null, 1L, "resting-dev", null, null);
        PendingOnboarding pendingOnboarding = new PendingOnboarding(
                "쉬는개발자",
                10L,
                "algorithm-study",
                "https://github.com/resting-dev/algorithm-study",
                "private",
                "main");

        CurrentUserResponse response = onboardingService.complete(user, 55L, pendingOnboarding);

        assertThat(response.repository().name()).isEqualTo("algorithm-study");
        assertThat(response.onboardingCompleted()).isTrue();
        verify(userRepository).save(user);
    }
}
