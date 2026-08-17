package com.rest.server.domain.form.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.form.dto.request.FormSubmitRequest;
import com.rest.server.domain.form.dto.response.FormDefinitionResponse;
import com.rest.server.domain.form.service.FormService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class FormController {

    private final FormService formService;

    @GetMapping("/api/forms/{slug}")
    public FormDefinitionResponse getFormDefinition(@PathVariable String slug) {
        return formService.getFormDefinition(slug);
    }

    @PostMapping("/api/forms/{slug}/submit")
    public ResponseEntity<Void> submitForm(
            @PathVariable String slug,
            @RequestBody @Valid FormSubmitRequest request,
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            HttpServletRequest httpRequest) {
        Long userId = principal != null ? principal.userId() : null;
        String ipAddress = getClientIp(httpRequest);
        formService.submitForm(slug, request.answers(), userId, ipAddress);
        return ResponseEntity.noContent().build();
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
