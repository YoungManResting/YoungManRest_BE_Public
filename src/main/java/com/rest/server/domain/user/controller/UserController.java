package com.rest.server.domain.user.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.auth.service.OAuthAccountService;
import com.rest.server.domain.github.exception.GithubErrorCode;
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
    public CurrentUserResponse me(Authentication authentication, CsrfToken csrfToken) {
        csrfToken.getToken();
        if (authentication == null
                || !(authentication.getPrincipal() instanceof ApplicationUserPrincipal principal)) {
            return CurrentUserResponse.unauthenticated();
        }
        if (principal.userId() == null) {
            return CurrentUserResponse.pendingRegistration();
        }
        return currentUserService.getCurrentUserResponse(principal.userId());
    }

    @PostMapping("/api/users/registration")
    public CurrentUserResponse completeRegistration(
            Authentication authentication,
            @RequestBody @Valid RegistrationRequest request,
            HttpServletRequest servletRequest) {
        ApplicationUserPrincipal principal = requiredPrincipal(authentication);
        if (principal.userId() == null) {
            User user = oAuthAccountService.register(principal.identity(), request.nickname());
            principal.completeRegistration(user.getId());
            servletRequest.getSession(false).setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());
        }
        return currentUserService.getCurrentUserResponse(principal.userId());
    }

    @PostMapping("/api/users/onboarding")
    public OnboardingStartResponse startOnboarding(
            Authentication authentication,
            HttpServletRequest servletRequest) {
        ApplicationUserPrincipal principal = requiredRegisteredPrincipal(authentication);
        User user = currentUserService.getRequiredUser(principal.userId());
        return onboardingService.start(user, servletRequest.getSession(true));
    }

    private ApplicationUserPrincipal requiredPrincipal(Authentication authentication) {
        if (authentication == null
                || !(authentication.getPrincipal() instanceof ApplicationUserPrincipal principal)) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }
        return principal;
    }

    private ApplicationUserPrincipal requiredRegisteredPrincipal(Authentication authentication) {
        ApplicationUserPrincipal principal = requiredPrincipal(authentication);
        if (principal.userId() == null) {
            throw new RestApiException(GithubErrorCode.UNAUTHENTICATED);
        }
        return principal;
    }
}
