package com.rest.server.domain.form.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.form.dto.request.FormCreateRequest;
import com.rest.server.domain.form.dto.request.FormFieldRequest;
import com.rest.server.domain.form.dto.request.FormUpdateRequest;
import com.rest.server.domain.form.dto.response.FormDefinitionResponse;
import com.rest.server.domain.form.dto.response.FormListResponse;
import com.rest.server.domain.form.dto.response.FormResponse;
import com.rest.server.domain.form.dto.response.FormSubmissionListResponse;
import com.rest.server.domain.form.dto.response.FormSubmissionResponse;
import com.rest.server.domain.form.entity.Form;
import com.rest.server.domain.form.entity.FormField;
import com.rest.server.domain.form.entity.FormSubmission;
import com.rest.server.domain.form.exception.FormErrorCode;
import com.rest.server.domain.form.repository.FormRepository;
import com.rest.server.domain.form.repository.FormSubmissionRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FormService {

    private static final int SUBMIT_RATE_LIMIT = 5;

    private final FormRepository formRepository;
    private final FormSubmissionRepository formSubmissionRepository;
    private final UserRepository userRepository;

    // ── Admin ──

    @Transactional(readOnly = true)
    public FormListResponse getForms(Long userId) {
        requireAdmin(userId);
        List<FormResponse> forms = formRepository.findByDeletedAtIsNullOrderByIdDesc()
                .stream()
                .map(FormResponse::from)
                .toList();
        return new FormListResponse(forms);
    }

    @Transactional(readOnly = true)
    public FormResponse getForm(Long userId, Long formId) {
        requireAdmin(userId);
        Form form = findForm(formId);
        return FormResponse.from(form);
    }

    @Transactional
    public FormResponse createForm(Long userId, FormCreateRequest request) {
        requireAdmin(userId);
        if (formRepository.existsBySlugAndDeletedAtIsNull(request.slug())) {
            throw new RestApiException(FormErrorCode.SLUG_DUPLICATE);
        }
        Form form = formRepository.save(Form.create(
                request.slug().trim(),
                request.title().trim(),
                request.subtitle() != null ? request.subtitle().trim() : "",
                toFields(request.fields())));
        if (request.published()) {
            form.update(form.getSlug(), form.getTitle(), form.getSubtitle(), form.getFields(), true);
        }
        return FormResponse.from(form);
    }

    @Transactional
    public FormResponse updateForm(Long userId, Long formId, FormUpdateRequest request) {
        requireAdmin(userId);
        Form form = findForm(formId);
        if (formRepository.existsBySlugAndIdNotAndDeletedAtIsNull(request.slug(), formId)) {
            throw new RestApiException(FormErrorCode.SLUG_DUPLICATE);
        }
        form.update(
                request.slug().trim(),
                request.title().trim(),
                request.subtitle() != null ? request.subtitle().trim() : "",
                toFields(request.fields()),
                request.published());
        return FormResponse.from(form);
    }

    @Transactional
    public void deleteForm(Long userId, Long formId) {
        requireAdmin(userId);
        findForm(formId).delete();
    }

    @Transactional(readOnly = true)
    public FormSubmissionListResponse getSubmissions(Long userId, Long formId) {
        requireAdmin(userId);
        findForm(formId);
        List<FormSubmissionResponse> submissions = formSubmissionRepository.findByFormIdOrderByIdDesc(formId)
                .stream()
                .map(FormSubmissionResponse::from)
                .toList();
        return new FormSubmissionListResponse(submissions);
    }

    // ── Public ──

    @Transactional(readOnly = true)
    public FormDefinitionResponse getFormDefinition(String slug) {
        Form form = formRepository.findBySlugAndDeletedAtIsNull(slug)
                .filter(Form::isPublished)
                .orElseThrow(() -> new RestApiException(FormErrorCode.NOT_FOUND));
        return FormDefinitionResponse.from(form);
    }

    @Transactional
    public void submitForm(String slug, Map<String, String> answers, Long userId, String ipAddress) {
        Form form = formRepository.findBySlugAndDeletedAtIsNull(slug)
                .filter(Form::isPublished)
                .orElseThrow(() -> new RestApiException(FormErrorCode.NOT_FOUND));

        Instant oneMinuteAgo = Instant.now().minus(1, ChronoUnit.MINUTES);
        long recentCount = formSubmissionRepository.countByIpAddressAndCreatedAtGreaterThanEqual(ipAddress, oneMinuteAgo);
        if (recentCount >= SUBMIT_RATE_LIMIT) {
            throw new RestApiException(FormErrorCode.RATE_LIMITED);
        }

        formSubmissionRepository.save(FormSubmission.create(form, userId, answers, ipAddress));
    }

    // ── Helpers ──

    private Form findForm(Long formId) {
        return formRepository.findByIdAndDeletedAtIsNull(formId)
                .orElseThrow(() -> new RestApiException(FormErrorCode.NOT_FOUND));
    }

    private void requireAdmin(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(FormErrorCode.FORBIDDEN));
        if (!user.isAdmin()) {
            throw new RestApiException(FormErrorCode.FORBIDDEN);
        }
    }

    private List<FormField> toFields(List<FormFieldRequest> requests) {
        List<FormField> fields = new java.util.ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            FormFieldRequest r = requests.get(i);
            fields.add(new FormField(
                    String.valueOf(i),
                    r.title().trim(),
                    r.description() != null ? r.description().trim() : "",
                    r.placeholder() != null ? r.placeholder().trim() : "",
                    r.required()));
        }
        return fields;
    }
}
