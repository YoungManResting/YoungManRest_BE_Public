package com.rest.server.domain.mandalart.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.mandalart.dto.request.MandalartSaveRequest;
import com.rest.server.domain.mandalart.dto.response.MandalartResponse;
import com.rest.server.domain.mandalart.exception.MandalartErrorCode;
import com.rest.server.domain.mandalart.service.MandalartService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequiredArgsConstructor
public class MandalartController {

    private final MandalartService mandalartService;

    @GetMapping("/api/mandalart")
    public MandalartResponse getMandalart(@AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return mandalartService.getMandalart(requireUserId(principal));
    }

    @PutMapping("/api/mandalart")
    public MandalartResponse saveMandalart(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid MandalartSaveRequest request) {
        return mandalartService.saveMandalart(requireUserId(principal), request.cells());
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(MandalartErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
