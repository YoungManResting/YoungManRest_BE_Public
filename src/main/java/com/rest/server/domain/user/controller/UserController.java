package com.rest.server.domain.user.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.auth.service.OAuthAccountService;
import com.rest.server.domain.github.exception.GithubErrorCode;
import com.rest.server.domain.user.dto.request.NicknameChangeRequest;
import com.rest.server.domain.user.dto.request.RegistrationRequest;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.dto.response.OnboardingStartResponse;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.service.CurrentUserService;
import com.rest.server.domain.user.service.OnboardingService;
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
    private final OAuthAccountService oAuthAccountService;

    @GetMapping("/api/users/me")
    public CurrentUserResponse me(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            CsrfToken csrfToken) {
        csrfToken.getToken();
        if (principal == null) {
            return CurrentUserResponse.unauthenticated();
        }
        if (principal.userId() == null) {
            return CurrentUserResponse.pendingRegistration();
        }
        return currentUserService.getCurrentUserResponse(principal.userId());
    }

    @PostMapping("/api/users/registration")
    public CurrentUserResponse completeRegistration(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid RegistrationRequest request,
            HttpServletRequest servletRequest) {
        ApplicationUserPrincipal authenticatedPrincipal = requirePrincipal(principal);
        if (authenticatedPrincipal.userId() == null) {
            User user = oAuthAccountService.register(authenticatedPrincipal.identity(), request.nickname());
            authenticatedPrincipal.completeRegistration(user.getId());
            servletRequest.getSession(false).setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());
        }
        return currentUserService.getCurrentUserResponse(authenticatedPrincipal.userId());
    }

    @PostMapping("/api/users/onboarding")
    public OnboardingStartResponse startOnboarding(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            HttpServletRequest servletRequest) {
        ApplicationUserPrincipal registeredPrincipal = requireRegisteredPrincipal(principal);
        User user = currentUserService.getRequiredUser(registeredPrincipal.userId());
        return onboardingService.start(user, servletRequest.getSession(true));
    }

    @PatchMapping("/api/users/nickname")
    public CurrentUserResponse changeNickname(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid NicknameChangeRequest request) {
        ApplicationUserPrincipal registeredPrincipal = requireRegisteredPrincipal(principal);
        return currentUserService.changeNickname(registeredPrincipal.userId(), request.nickname());
    }

    private ApplicationUserPrincipal requirePrincipal(ApplicationUserPrincipal principal) {
        if (principal == null) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }
        return principal;
    }

    private ApplicationUserPrincipal requireRegisteredPrincipal(ApplicationUserPrincipal principal) {
        ApplicationUserPrincipal authenticatedPrincipal = requirePrincipal(principal);
        if (authenticatedPrincipal.userId() == null) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }
        return authenticatedPrincipal;
    }
}
