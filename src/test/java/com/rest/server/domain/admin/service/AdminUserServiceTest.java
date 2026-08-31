package com.rest.server.domain.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.admin.dto.response.AdminUserSummaryResponse;
import com.rest.server.domain.admin.dto.response.AdminUserListResponse;
import com.rest.server.domain.auth.entity.OAuthAccount;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.repository.OAuthAccountRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OAuthAccountRepository oauthAccountRepository;

    @Mock
    private AdminAccessService adminAccessService;

    private AdminUserService adminUserService() {
        return new AdminUserService(userRepository, oauthAccountRepository, adminAccessService, "Asia/Seoul");
    }

    @Test
    void summarizesTotalSignupAndActiveUserCounts() {
        when(userRepository.countByDeletedAtIsNull()).thenReturn(12L);
        when(userRepository.countByDeletedAtIsNullAndCreatedAtGreaterThanEqual(any(Instant.class))).thenReturn(3L);
        when(userRepository.countByDeletedAtIsNullAndLastActiveAtGreaterThanEqual(any(Instant.class))).thenReturn(5L);

        AdminUserSummaryResponse summary = adminUserService().getSummary(1L);

        assertThat(summary.totalUsers()).isEqualTo(12L);
        assertThat(summary.todaySignups()).isEqualTo(3L);
        assertThat(summary.todayActiveUsers()).isEqualTo(5L);
        verify(adminAccessService).requireAdmin(1L);
    }

    @Test
    void includesTheOauthProviderForEachUser() {
        User user = mock(User.class);
        OAuthAccount oauthAccount = mock(OAuthAccount.class);
        when(user.getId()).thenReturn(7L);
        when(userRepository.findByDeletedAtIsNullOrderByIdDesc()).thenReturn(List.of(user));
        when(oauthAccountRepository.findByUserIdIn(List.of(7L))).thenReturn(List.of(oauthAccount));
        when(oauthAccount.getUser()).thenReturn(user);
        when(oauthAccount.getProvider()).thenReturn(OAuthProvider.GITHUB);

        AdminUserListResponse response = adminUserService().getUsers(1L);

        assertThat(response.users()).singleElement().satisfies(userResponse ->
                assertThat(userResponse.oauthProvider()).isEqualTo(OAuthProvider.GITHUB));
        verify(adminAccessService).requireAdmin(1L);
    }
}
