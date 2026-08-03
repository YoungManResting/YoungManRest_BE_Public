package com.rest.server.domain.user.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.user.dto.request.OnboardingRequest;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.service.CurrentUserService;
import com.rest.server.domain.user.service.OnboardingService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequiredArgsConstructor
public class UserController {

    private final CurrentUserService currentUserService;
    private final OnboardingService onboardingService;

    @GetMapping("/api/users/me")
    public CurrentUserResponse me(Authentication authentication, CsrfToken csrfToken) {
        csrfToken.getToken();

        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User principal)) {
            return CurrentUserResponse.unauthenticated();
        }
        return CurrentUserResponse.from(currentUserService.getRequiredUser(principal));
    }

    @PostMapping("/api/users/onboarding")
    public OnboardingStartResponse completeOnboarding(
            Authentication authentication,
            @RequestBody @Valid OnboardingRequest request,
            HttpServletRequest servletRequest) {
        if (!(authentication.getPrincipal() instanceof OAuth2User principal)) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }

        User user = currentUserService.getRequiredUser(principal);
        return onboardingService.start(
                user,
                request,
                servletRequest.getSession(true));
    }
}
