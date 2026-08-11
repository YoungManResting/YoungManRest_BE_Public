package com.rest.server.domain.auth.controller;

import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import com.rest.server.domain.auth.dto.request.MobileSessionRequest;
import com.rest.server.domain.auth.dto.response.MobileLoginCompleteResponse;
import com.rest.server.domain.auth.entity.OAuthProvider;
import com.rest.server.domain.auth.exception.MobileAuthErrorCode;
import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.auth.security.MobileUserPrincipal;
import com.rest.server.domain.auth.service.MobileAuthService;
import com.rest.server.domain.user.dto.response.CurrentUserResponse;
import com.rest.server.domain.user.service.CurrentUserService;
import com.rest.server.global.exception.RestApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequiredArgsConstructor
public class MobileAuthController {

    private final MobileAuthService mobileAuthService;
    private final CurrentUserService currentUserService;

    @GetMapping("/api/mobile/auth/oauth2/authorization/{provider}")
    public RedirectView begin(
            @PathVariable String provider,
            @RequestParam String state,
            @RequestParam("code_challenge") String codeChallenge,
            @RequestParam("redirect_uri") String redirectUri,
            HttpServletRequest request) {
        String registrationId;
        try {
            registrationId = OAuthProvider.fromRegistrationId(provider).name().toLowerCase();
        } catch (IllegalArgumentException exception) {
            throw new RestApiException(MobileAuthErrorCode.INVALID_MOBILE_AUTH_REQUEST);
        }
        mobileAuthService.begin(request.getSession(true), state, codeChallenge, redirectUri);
        return new RedirectView("/oauth2/authorization/" + registrationId);
    }

    @PostMapping("/api/mobile/auth/complete")
    public MobileLoginCompleteResponse complete(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            HttpServletRequest request) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(MobileAuthErrorCode.INVALID_MOBILE_AUTH_REQUEST);
        }
        return new MobileLoginCompleteResponse(
                mobileAuthService.issueCode(request.getSession(false), principal.userId()));
    }

    @PostMapping("/api/mobile/auth/session")
    public CurrentUserResponse exchange(
            @RequestBody @Valid MobileSessionRequest requestBody,
            HttpServletRequest request) {
        Long userId = mobileAuthService.consumeCode(
                requestBody.code(),
                requestBody.state(),
                requestBody.codeVerifier());
        CurrentUserResponse currentUser = currentUserService.getCurrentUserResponse(userId);

        MobileUserPrincipal principal = new MobileUserPrincipal(userId);
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        HttpSession mobileSession = request.getSession(true);
        mobileSession.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                securityContext);
        return currentUser;
    }
}
