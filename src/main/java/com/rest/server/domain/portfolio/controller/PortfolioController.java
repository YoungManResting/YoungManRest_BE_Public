package com.rest.server.domain.portfolio.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.portfolio.dto.request.PortfolioSaveRequest;
import com.rest.server.domain.portfolio.dto.request.PortfolioVisibilityRequest;
import com.rest.server.domain.portfolio.dto.response.PortfolioResponse;
import com.rest.server.domain.portfolio.exception.PortfolioErrorCode;
import com.rest.server.domain.portfolio.service.PortfolioService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping("/api/portfolios/me")
    public PortfolioResponse getOwnPortfolio(@AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return portfolioService.getOwnPortfolio(requireUserId(principal));
    }

    @PutMapping("/api/portfolios/me")
    public PortfolioResponse savePortfolio(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid PortfolioSaveRequest request) {
        return portfolioService.savePortfolio(requireUserId(principal), request.title(), request.content());
    }

    @PatchMapping("/api/portfolios/me/visibility")
    public PortfolioResponse updateVisibility(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid PortfolioVisibilityRequest request) {
        return portfolioService.updateVisibility(requireUserId(principal), request.published());
    }

    @GetMapping("/api/public/portfolios/{userId}")
    public PortfolioResponse getPublicPortfolio(@PathVariable Long userId) {
        return portfolioService.getPublicPortfolio(userId);
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(PortfolioErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
