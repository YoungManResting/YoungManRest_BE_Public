package com.rest.server.domain.admin.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.admin.dto.response.AdminDatabaseSchemaResponse;
import com.rest.server.domain.admin.exception.AdminErrorCode;
import com.rest.server.domain.admin.service.AdminDatabaseSchemaService;
import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AdminDatabaseSchemaController {

    private final AdminDatabaseSchemaService adminDatabaseSchemaService;

    @GetMapping("/api/admin/database-schema")
    public AdminDatabaseSchemaResponse getSchema(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return adminDatabaseSchemaService.getSchema(requireUserId(principal));
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(AdminErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
