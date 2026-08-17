package com.rest.server.domain.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.admin.dto.response.AdminUserSummaryResponse;
import com.rest.server.domain.admin.exception.AdminErrorCode;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    private AdminUserService adminUserService() {
        return new AdminUserService(userRepository, "Asia/Seoul");
    }

    @Test
    void rejectsUsersWithoutAdminPermission() {
        User user = mock(User.class);
        when(user.isAdmin()).thenReturn(false);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> adminUserService().getSummary(1L))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(AdminErrorCode.FORBIDDEN);
    }

    @Test
    void summarizesTotalSignupAndActiveUserCounts() {
        User admin = mock(User.class);
        when(admin.isAdmin()).thenReturn(true);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countByDeletedAtIsNull()).thenReturn(12L);
        when(userRepository.countByDeletedAtIsNullAndCreatedAtGreaterThanEqual(any(Instant.class))).thenReturn(3L);
        when(userRepository.countByDeletedAtIsNullAndLastActiveAtGreaterThanEqual(any(Instant.class))).thenReturn(5L);

        AdminUserSummaryResponse summary = adminUserService().getSummary(1L);

        assertThat(summary.totalUsers()).isEqualTo(12L);
        assertThat(summary.todaySignups()).isEqualTo(3L);
        assertThat(summary.todayActiveUsers()).isEqualTo(5L);
    }
}
