package com.rest.server.domain.file.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.file.dto.response.CollaborationStateResponse;
import com.rest.server.domain.file.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.file.dto.response.StudyGroupDocumentItem;
import com.rest.server.domain.file.dto.response.StudyGroupDocumentListResponse;
import com.rest.server.domain.file.entity.Document;
import com.rest.server.domain.file.repository.DocumentRepository;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupDocumentService {

    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final DocumentRepository documentRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;

    @Value("${app.collaboration.websocket-url}")
    private String webSocketUrl;

    @Value("${app.collaboration.token-secret}")
    private String tokenSecret;

    @Value("${app.collaboration.internal-secret}")
    private String internalSecret;

    @Transactional(readOnly = true)
    public StudyGroupDocumentListResponse getDocuments(Long userId, Long studyGroupId) {
        assertActiveMember(userId, studyGroupId);
        List<StudyGroupDocumentItem> documents = documentRepository.findStudyGroupDocuments(studyGroupId)
                .stream()
                .map(StudyGroupDocumentItem::from)
                .toList();
        return new StudyGroupDocumentListResponse(documents);
    }

    @Transactional
    public void updateContent(Long userId, Long studyGroupId, Long documentId, String content) {
        assertActiveMember(userId, studyGroupId);
        findDocument(studyGroupId, documentId).updateContent(content);
    }

    @Transactional(readOnly = true)
    public CollaborationTicketResponse createTicket(Long userId, Long studyGroupId, Long documentId) {
        assertActiveMember(userId, studyGroupId);
        findDocument(studyGroupId, documentId);

        long expiresAt = Instant.now().plusSeconds(60).getEpochSecond();
        String payload = "%d:%d:%d:%d".formatted(userId, studyGroupId, documentId, expiresAt);
        String encodedPayload = URL_ENCODER.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String token = encodedPayload + "." + URL_ENCODER.encodeToString(sign(encodedPayload));

        return new CollaborationTicketResponse(webSocketUrl, "document-" + documentId, token);
    }

    @Transactional(readOnly = true)
    public CollaborationStateResponse getState(String providedSecret, Long documentId) {
        assertInternalSecret(providedSecret);
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_DOCUMENT));
        String state = document.getYjsState() == null
                ? ""
                : Base64.getEncoder().encodeToString(document.getYjsState());
        return new CollaborationStateResponse(state, document.getName(), document.getContent());
    }

    @Transactional
    public void updateState(String providedSecret, Long documentId, String state, String content) {
        assertInternalSecret(providedSecret);
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_DOCUMENT));
        document.updateYjsState(Base64.getDecoder().decode(state));
        if (content != null) {
            document.updateContent(content);
        }
    }

    private Document findDocument(Long studyGroupId, Long documentId) {
        return documentRepository.findStudyGroupDocument(studyGroupId, documentId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_DOCUMENT));
    }

    private void assertActiveMember(Long userId, Long studyGroupId) {
        var member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }

    private byte[] sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(tokenSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) {
            throw new IllegalStateException("협업 토큰을 생성할 수 없습니다.", exception);
        }
    }

    private void assertInternalSecret(String providedSecret) {
        if (providedSecret == null || !java.security.MessageDigest.isEqual(
                internalSecret.getBytes(StandardCharsets.UTF_8),
                providedSecret.getBytes(StandardCharsets.UTF_8))) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }
}
