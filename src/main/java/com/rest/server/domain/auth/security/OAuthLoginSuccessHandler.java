package com.rest.server.domain.auth.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthLoginSuccessHandler implements AuthenticationSuccessHandler {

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
            response.sendRedirect(frontendUrl + "/onboarding/nickname");
            return;
        }

        response.sendRedirect(frontendUrl + "/");
    }
}
