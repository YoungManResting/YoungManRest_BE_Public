package com.rest.server.domain.auth.controller;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.dto.response.CsrfTokenResponse;

@RestController
public class CsrfTokenController {

    @GetMapping("/api/auth/csrf")
    public CsrfTokenResponse csrf(CsrfToken csrfToken) {
        return CsrfTokenResponse.from(csrfToken);
    }
}
