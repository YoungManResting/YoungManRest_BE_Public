package com.rest.server.domain.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.github.service.GitHubInstallationService;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceTest {

    @Mock
    GitHubInstallationService gitHubInstallationService;

    @InjectMocks
    OnboardingService onboardingService;

    @Test
    void startsRepositoryInstallation() {
        User user = User.create("쉬는개발자");
        org.mockito.Mockito.when(gitHubInstallationService.begin(any(), any(), any()))
                .thenReturn(new OnboardingStartResponse("https://github.com/apps/rested/installations/new"));

        OnboardingStartResponse response = onboardingService.start(user, null);

        assertThat(response.installationUrl()).endsWith("installations/new");
        verify(gitHubInstallationService).begin(
                null,
                user,
                "/onboarding/repository");
    }
}
