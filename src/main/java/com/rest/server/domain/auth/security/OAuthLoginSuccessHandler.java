package com.rest.server.domain.auth.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.rest.server.domain.auth.service.MobileAuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthLoginSuccessHandler implements AuthenticationSuccessHandler {

    private final MobileAuthService mobileAuthService;

    public OAuthLoginSuccessHandler(MobileAuthService mobileAuthService) {
        this.mobileAuthService = mobileAuthService;
    }

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        if (!(authentication.getPrincipal() instanceof ApplicationUserPrincipal principal)) {
            response.sendRedirect(frontendUrl + "/login?error=oauth-login");
            return;
        }

        if (principal.userId() == null) {
            boolean mobileLogin = request.getSession(false) != null
                    && request.getSession(false).getAttribute(MobileAuthService.LOGIN_REQUEST_SESSION_KEY) != null;
            response.sendRedirect(frontendUrl + (mobileLogin
                    ? "/webview/onboarding/nickname?mobile=1"
                    : "/onboarding/nickname"));
            return;
        }

        if (request.getSession(false) != null
                && request.getSession(false).getAttribute(MobileAuthService.LOGIN_REQUEST_SESSION_KEY) != null) {
            response.sendRedirect(mobileAuthService.issueCode(request.getSession(false), principal.userId()));
            return;
        }

        response.sendRedirect(frontendUrl + "/");
    }
}
