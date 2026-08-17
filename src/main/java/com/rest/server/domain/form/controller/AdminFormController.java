package com.rest.server.domain.form.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.form.dto.request.FormCreateRequest;
import com.rest.server.domain.form.dto.request.FormUpdateRequest;
import com.rest.server.domain.form.dto.response.FormListResponse;
import com.rest.server.domain.form.dto.response.FormResponse;
import com.rest.server.domain.form.dto.response.FormSubmissionListResponse;
import com.rest.server.domain.form.exception.FormErrorCode;
import com.rest.server.domain.form.service.FormService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AdminFormController {

    private final FormService formService;

    @GetMapping("/api/admin/forms")
    public FormListResponse getForms(
            @AuthenticationPrincipal ApplicationUserPrincipal principal) {
        return formService.getForms(requireUserId(principal));
    }

    @GetMapping("/api/admin/forms/{formId}")
    public FormResponse getForm(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long formId) {
        return formService.getForm(requireUserId(principal), formId);
    }

    @PostMapping("/api/admin/forms")
    public ResponseEntity<FormResponse> createForm(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid FormCreateRequest request) {
        FormResponse response = formService.createForm(requireUserId(principal), request);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/api/admin/forms/{formId}")
    public FormResponse updateForm(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long formId,
            @RequestBody @Valid FormUpdateRequest request) {
        return formService.updateForm(requireUserId(principal), formId, request);
    }

    @DeleteMapping("/api/admin/forms/{formId}")
    public ResponseEntity<Void> deleteForm(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long formId) {
        formService.deleteForm(requireUserId(principal), formId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/admin/forms/{formId}/submissions")
    public FormSubmissionListResponse getSubmissions(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long formId) {
        return formService.getSubmissions(requireUserId(principal), formId);
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(FormErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
