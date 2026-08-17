package com.rest.server.domain.admin.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.admin.dto.response.AdminUserListResponse;
import com.rest.server.domain.admin.dto.response.AdminUserSummaryResponse;
import com.rest.server.domain.admin.exception.AdminErrorCode;
import com.rest.server.domain.admin.service.AdminUserService;
import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping("/api/admin/users/summary")
    public AdminUserSummaryResponse getSummary(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return adminUserService.getSummary(requireUserId(principal));
    }

    @GetMapping("/api/admin/users")
    public AdminUserListResponse getUsers(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return adminUserService.getUsers(requireUserId(principal));
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(AdminErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
