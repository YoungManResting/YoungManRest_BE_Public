package com.rest.server.domain.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.auth.entity.OAuthAccount;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.repository.OAuthAccountRepository;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    GitHubConnectionRepository gitHubConnectionRepository;

    @Mock
    OAuthAccountRepository oAuthAccountRepository;

    @InjectMocks
    CurrentUserService currentUserService;

    @Test
    void includesTheOriginalOauthProviderInTheCurrentUserResponse() {
        Long userId = 1L;
        User user = org.mockito.Mockito.mock(User.class);
        OAuthAccount oauthAccount = org.mockito.Mockito.mock(OAuthAccount.class);
        when(userRepository.findByIdAndDeletedAtIsNull(userId)).thenReturn(Optional.of(user));
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(userId)).thenReturn(Optional.empty());
        when(oAuthAccountRepository.findByUserId(userId))
                .thenReturn(Optional.of(oauthAccount));
        when(oauthAccount.getProvider()).thenReturn(OAuthProvider.GOOGLE);

        CurrentUserResponse response = currentUserService.getCurrentUserResponse(userId);

        assertThat(response.oauthProvider()).isEqualTo(OAuthProvider.GOOGLE);
    }

    @Test
    void doesNotExposeAnOAuthEraGitHubConnectionAsAnAppConnection() {
        User user = org.mockito.Mockito.mock(User.class);
        GitHubConnection connection = org.mockito.Mockito.mock(GitHubConnection.class);
        when(user.getId()).thenReturn(1L);
        when(user.getNickname()).thenReturn("user");
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.of(connection));
        when(oAuthAccountRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(connection.isGithubAppConnected()).thenReturn(false);

        CurrentUserResponse response = currentUserService.getCurrentUserResponse(1L);

        assertThat(response.githubLogin()).isNull();
        assertThat(response.repository()).isNull();
        assertThat(response.onboardingCompleted()).isFalse();
    }
}
