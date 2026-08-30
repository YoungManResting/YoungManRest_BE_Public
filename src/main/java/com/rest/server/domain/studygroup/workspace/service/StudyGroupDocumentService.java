package com.rest.server.domain.studygroup.workspace.service;

import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationStateResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationDocumentUpdateResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupDocumentItem;
import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupDocumentListResponse;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupDocument;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupDocumentRepository;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupDocumentService {

    private final StudyGroupDocumentRepository documentRepository;
    private final StudyGroupWorkspaceAccessService workspaceAccessService;
    private final StudyGroupScheduleParser scheduleParser;
    private final StudyGroupSourceCodeService sourceCodeService;
    private final StudyGroupCollaborationTokenService collaborationTokenService;
    private final StudyGroupCollaborationInternalAccessService collaborationInternalAccessService;

    @Value("${app.collaboration.websocket-url}")
    private String webSocketUrl;

    @Transactional(readOnly = true)
    public StudyGroupDocumentListResponse getDocuments(Long userId, Long studyGroupId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        List<StudyGroupDocumentItem> documents = documentRepository.findStudyGroupDocuments(studyGroupId)
                .stream()
                .map(StudyGroupDocumentItem::from)
                .toList();
        return new StudyGroupDocumentListResponse(documents);
    }

    @Transactional(readOnly = true)
    public CollaborationTicketResponse createTicket(Long userId, Long studyGroupId, Long documentId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        findDocument(studyGroupId, documentId);

        String token = collaborationTokenService.createToken(
                userId, studyGroupId, "document", documentId, "write");

        return new CollaborationTicketResponse(webSocketUrl, "document-" + documentId, token);
    }

    @Transactional(readOnly = true)
    public CollaborationStateResponse getState(String providedSecret, Long documentId) {
        collaborationInternalAccessService.assertAuthorized(providedSecret);
        StudyGroupDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_DOCUMENT));
        String state = document.getYjsState() == null
                ? ""
                : Base64.getEncoder().encodeToString(document.getYjsState());
        return new CollaborationStateResponse(state, document.getName(), document.getContent());
    }

    @Transactional
    public CollaborationDocumentUpdateResponse updateState(
            String providedSecret, Long documentId, String state, String content) {
        collaborationInternalAccessService.assertAuthorized(providedSecret);
        StudyGroupDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_DOCUMENT));
        document.updateYjsState(Base64.getDecoder().decode(state));
        if (content == null) {
            return new CollaborationDocumentUpdateResponse(false);
        }
        document.updateContent(content);
        boolean sourceCodesChanged = "일정.md".equals(document.getName())
                && sourceCodeService.reconcileSchedule(
                        document.getFolder().getStudyGroup().getId(),
                        scheduleParser.parseProblems(content));
        return new CollaborationDocumentUpdateResponse(sourceCodesChanged);
    }

    @Transactional
    public void reconcileScheduleForStudyGroup(Long studyGroupId) {
        StudyGroupDocument schedule = documentRepository.findScheduleDocument(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_DOCUMENT));
        sourceCodeService.reconcileSchedule(studyGroupId, scheduleParser.parseProblems(schedule.getContent()));
    }

    private StudyGroupDocument findDocument(Long studyGroupId, Long documentId) {
        return documentRepository.findStudyGroupDocument(studyGroupId, documentId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_DOCUMENT));
    }

}
