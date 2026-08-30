package com.rest.server.domain.studygroup.workspace.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeCommentListResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeCommentResponse;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeComment;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeCommentRepository;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupSourceCodeCommentService {

    private final StudyGroupWorkspaceAccessService workspaceAccessService;
    private final StudyGroupSourceCodeCommentRepository commentRepository;
    private final UserRepository userRepository;
    private final StudyGroupCollaborationTokenService collaborationTokenService;
    private final StudyGroupCollaborationInternalAccessService collaborationInternalAccessService;

    @org.springframework.beans.factory.annotation.Value("${app.collaboration.websocket-url}")
    private String webSocketUrl;

    @Transactional(readOnly = true)
    public SourceCodeCommentListResponse getComments(Long userId, Long studyGroupId, Long sourceCodeId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        return new SourceCodeCommentListResponse(commentRepository
                .findActiveCommentsBySourceCodeId(sourceCodeId)
                .stream()
                .map(SourceCodeCommentResponse::from)
                .toList());
    }

    @Transactional
    public SourceCodeCommentResponse createComment(
            Long userId, Long studyGroupId, Long sourceCodeId, String content) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        StudyGroupSourceCodeComment comment = commentRepository.save(StudyGroupSourceCodeComment.create(
                sourceCode, userRepository.getReferenceById(userId), content.trim()));
        return SourceCodeCommentResponse.from(comment);
    }

    @Transactional
    public SourceCodeCommentResponse updateComment(
            Long userId, Long studyGroupId, Long sourceCodeId, Long commentId, String content) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCodeComment comment = getComment(sourceCodeId, commentId);
        assertAuthor(comment, userId);
        comment.updateContent(content.trim());
        return SourceCodeCommentResponse.from(comment);
    }

    @Transactional
    public void deleteComment(Long userId, Long studyGroupId, Long sourceCodeId, Long commentId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCodeComment comment = getComment(sourceCodeId, commentId);
        assertAuthor(comment, userId);
        comment.delete();
    }

    @Transactional(readOnly = true)
    public CollaborationTicketResponse createTicket(Long userId, Long studyGroupId, Long sourceCodeId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        return new CollaborationTicketResponse(
                webSocketUrl,
                "source-comment-" + sourceCodeId,
                collaborationTokenService.createToken(
                        userId, studyGroupId, "source-comment", sourceCodeId, "write"));
    }

    @Transactional(readOnly = true)
    public SourceCodeCommentResponse getCommentForBroadcast(
            String providedSecret, Long sourceCodeId, Long commentId, Long authorId) {
        collaborationInternalAccessService.assertAuthorized(providedSecret);
        StudyGroupSourceCodeComment comment = getComment(sourceCodeId, commentId);
        if (!comment.getAuthor().getId().equals(authorId)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
        return SourceCodeCommentResponse.from(comment);
    }

    private StudyGroupSourceCodeComment getComment(Long sourceCodeId, Long commentId) {
        return commentRepository.findByIdAndSourceCodeIdAndDeletedAtIsNull(commentId, sourceCodeId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE_COMMENT));
    }

    private void assertAuthor(StudyGroupSourceCodeComment comment, Long userId) {
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }

}
