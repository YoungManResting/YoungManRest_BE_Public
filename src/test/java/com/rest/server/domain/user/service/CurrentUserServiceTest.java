package com.rest.server.domain.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.auth.entity.OAuthAccount;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.repository.OAuthAccountRepository;
import com.rest.server.domain.github.repository.GitHubConnectionRepository;
import com.rest.server.domain.github.entity.GitHubConnection;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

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
        when(user.getId()).thenReturn(userId);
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

    @Test
    void changesTheCurrentUsersNickname() {
        User user = User.create("이전닉네임");
        ReflectionTestUtils.setField(user, "id", 1L);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(gitHubConnectionRepository.findByUserIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());
        when(oAuthAccountRepository.findByUserId(1L)).thenReturn(Optional.empty());

        CurrentUserResponse response = currentUserService.changeNickname(1L, "새닉네임");

        assertThat(response.nickname()).isEqualTo("새닉네임");
        assertThat(user.getNickname()).isEqualTo("새닉네임");
    }

    @Test
    void rejectsANicknameUsedByAnotherActiveUser() {
        User user = User.create("현재닉네임");
        ReflectionTestUtils.setField(user, "id", 1L);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByNicknameIgnoreCaseAndDeletedAtIsNullAndIdNot("이미사용중", 1L))
                .thenReturn(true);

        assertThatThrownBy(() -> currentUserService.changeNickname(1L, "이미사용중"))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(UserErrorCode.DUPLICATE_NICKNAME);
    }

    @Test
    void rejectsNicknameChangeWhenItWasAlreadyChangedTodayInKorea() {
        User user = User.create("현재닉네임");
        ReflectionTestUtils.setField(user, "id", 1L);
        ReflectionTestUtils.setField(user, "lastNicknameChangedAt", Instant.now());
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> currentUserService.changeNickname(1L, "새닉네임"))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(UserErrorCode.NICKNAME_CHANGE_LIMIT_EXCEEDED);
    }
}
