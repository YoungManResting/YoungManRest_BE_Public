package com.rest.server.domain.admin.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.admin.dto.response.AdminUserListResponse;
import com.rest.server.domain.admin.dto.response.AdminUserResponse;
import com.rest.server.domain.admin.dto.response.AdminUserSummaryResponse;
import com.rest.server.domain.user.repository.UserRepository;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final AdminAccessService adminAccessService;
    private final ZoneId businessTimeZone;

    public AdminUserService(
            UserRepository userRepository,
            AdminAccessService adminAccessService,
            @Value("${app.business-time-zone}") String businessTimeZone) {
        this.userRepository = userRepository;
        this.adminAccessService = adminAccessService;
        this.businessTimeZone = ZoneId.of(businessTimeZone);
    }

    @Transactional(readOnly = true)
    public AdminUserSummaryResponse getSummary(Long userId) {
        adminAccessService.requireAdmin(userId);
        Instant startOfToday = startOfToday();
        return new AdminUserSummaryResponse(
                userRepository.countByDeletedAtIsNull(),
                userRepository.countByDeletedAtIsNullAndCreatedAtGreaterThanEqual(startOfToday),
                userRepository.countByDeletedAtIsNullAndLastActiveAtGreaterThanEqual(startOfToday));
    }

    @Transactional(readOnly = true)
    public AdminUserListResponse getUsers(Long userId) {
        adminAccessService.requireAdmin(userId);
        List<AdminUserResponse> users = userRepository
                .findByDeletedAtIsNullOrderByIdDesc()
                .stream()
                .map(AdminUserResponse::from)
                .toList();
        return new AdminUserListResponse(users);
    }

    /** 가입자와 활동 유저는 서비스 기준 시간대의 하루 경계로 집계한다. */
    private Instant startOfToday() {
        return LocalDate.now(businessTimeZone).atStartOfDay(businessTimeZone).toInstant();
    }
}
