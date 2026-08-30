package com.rest.server.domain.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.admin.dto.response.AdminUserSummaryResponse;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AdminAccessService adminAccessService;

    private AdminUserService adminUserService() {
        return new AdminUserService(userRepository, adminAccessService, "Asia/Seoul");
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
}
