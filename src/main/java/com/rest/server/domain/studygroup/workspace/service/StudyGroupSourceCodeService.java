package com.rest.server.domain.studygroup.workspace.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeMemoUpdateRequest;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationStateResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeMemoResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeListResponse;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeComment;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeMemo;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeCommentRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeMemoRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupWorkspaceFolderRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupSourceCodeService {

    private static final String JAVA_TEMPLATE = "public class Solution {\n    public static void main(String[] args) {\n    }\n}\n";

    private final StudyGroupSourceCodeRepository sourceCodeRepository;
    private final StudyGroupSourceCodeMemoRepository sourceCodeMemoRepository;
    private final StudyGroupSourceCodeCommentRepository sourceCodeCommentRepository;
    private final StudyGroupWorkspaceFolderRepository folderRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;
    private final StudyGroupWorkspaceAccessService workspaceAccessService;
    private final StudyGroupCollaborationTokenService collaborationTokenService;
    private final StudyGroupCollaborationInternalAccessService collaborationInternalAccessService;

    @Value("${app.collaboration.websocket-url}")
    private String webSocketUrl;

    @Transactional(readOnly = true)
    public StudyGroupSourceCodeListResponse getSourceCodes(Long userId, Long studyGroupId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        return sourceCodes(studyGroupId);
    }

    @Transactional
    public boolean reconcileSchedule(Long studyGroupId, List<StudyGroupScheduleProblem> problems) {
        var rootFolder = folderRepository
                .findFirstByStudyGroupIdAndParentIsNullAndDeletedAtIsNullOrderById(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        List<StudyGroupMember> members = studyGroupMemberRepository
                .findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByJoinedAtAsc(
                        studyGroupId, StudyGroupMemberStatus.ACTIVE);
        Map<String, StudyGroupSourceCode> sourcesByKey = sourceCodeRepository
                .findAllByStudyGroupIdIncludingDeleted(studyGroupId)
                .stream()
                .collect(Collectors.toMap(
                        sourceCode -> sourceKey(sourceCode.getOwner().getId(), sourceCode.getProblemKey()),
                        Function.identity()));
        Set<String> requestedProblemKeys = problems.stream()
                .map(StudyGroupScheduleProblem::problemKey)
                .collect(Collectors.toSet());
        boolean changed = false;

        for (StudyGroupSourceCode sourceCode : sourcesByKey.values()) {
            if (!sourceCode.isDeleted() && !requestedProblemKeys.contains(sourceCode.getProblemKey())) {
                deleteSourceCode(sourceCode);
                changed = true;
            }
        }

        for (StudyGroupScheduleProblem problem : problems) {
            for (StudyGroupMember member : members) {
                String key = sourceKey(member.getUser().getId(), problem.problemKey());
                StudyGroupSourceCode sourceCode = sourcesByKey.get(key);
                if (sourceCode == null) {
                    sourceCodeRepository.save(StudyGroupSourceCode.create(
                            rootFolder,
                            member.getUser().getNickname(),
                            rootFolder.getStudyGroup(),
                            member.getUser(),
                            problem.problemKey(),
                            problem.problemTitle(),
                            "JAVA",
                            JAVA_TEMPLATE));
                    changed = true;
                } else {
                    if (sourceCode.isDeleted()) {
                        restoreSourceCode(sourceCode);
                        changed = true;
                    }
                    if (!sourceCode.getProblemTitle().equals(problem.problemTitle())) {
                        sourceCode.updateProblemTitle(problem.problemTitle());
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    @Transactional
    public void updateLanguage(Long userId, Long studyGroupId, Long sourceCodeId, String language) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        assertOwner(userId, sourceCode);
        sourceCode.updateLanguage(language);
    }

    @Transactional(readOnly = true)
    public SourceCodeMemoResponse getMemo(Long userId, Long studyGroupId, Long sourceCodeId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        return sourceCodeMemoRepository.findBySourceCodeIdAndDeletedAtIsNull(sourceCodeId)
                .map(SourceCodeMemoResponse::from)
                .orElseGet(SourceCodeMemoResponse::empty);
    }

    @Transactional
    public SourceCodeMemoResponse updateMemo(
            Long userId,
            Long studyGroupId,
            Long sourceCodeId,
            SourceCodeMemoUpdateRequest request) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        assertOwner(userId, sourceCode);
        StudyGroupSourceCodeMemo memo = sourceCodeMemoRepository
                .findBySourceCodeIdAndDeletedAtIsNull(sourceCodeId)
                .orElseGet(() -> sourceCodeMemoRepository.save(StudyGroupSourceCodeMemo.create(sourceCode)));
        memo.updateMemo(
                request.timeComplexity(),
                request.spaceComplexity(),
                request.approach(),
                request.keyIdea());
        return SourceCodeMemoResponse.from(memo);
    }

    @Transactional
    public void updateCompletion(Long userId, Long studyGroupId, Long sourceCodeId, boolean completed) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        assertOwner(userId, sourceCode);
        StudyGroupSourceCodeMemo memo = sourceCodeMemoRepository
                .findBySourceCodeIdAndDeletedAtIsNull(sourceCodeId)
                .orElseGet(() -> sourceCodeMemoRepository.save(StudyGroupSourceCodeMemo.create(sourceCode)));
        memo.updateCompleted(completed);
    }

    @Transactional(readOnly = true)
    public CollaborationTicketResponse createTicket(Long userId, Long studyGroupId, Long sourceCodeId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        String access = sourceCode.getOwner().getId().equals(userId) ? "write" : "read";
        return new CollaborationTicketResponse(
                webSocketUrl,
                "source-" + sourceCodeId,
                collaborationTokenService.createToken(
                        userId, studyGroupId, "source", sourceCodeId, access));
    }

    @Transactional(readOnly = true)
    public CollaborationStateResponse getState(String providedSecret, Long sourceCodeId) {
        collaborationInternalAccessService.assertAuthorized(providedSecret);
        StudyGroupSourceCode sourceCode = sourceCodeRepository.findByIdAndDeletedAtIsNull(sourceCodeId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
        String state = sourceCode.getYjsState() == null
                ? ""
                : Base64.getEncoder().encodeToString(sourceCode.getYjsState());
        return new CollaborationStateResponse(state, sourceCode.getName(), sourceCode.getContent());
    }

    @Transactional
    public void updateState(String providedSecret, Long sourceCodeId, String state, String content) {
        collaborationInternalAccessService.assertAuthorized(providedSecret);
        StudyGroupSourceCode sourceCode = sourceCodeRepository.findByIdAndDeletedAtIsNull(sourceCodeId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
        sourceCode.updateYjsState(Base64.getDecoder().decode(state));
        if (content != null) {
            sourceCode.updateContent(content);
        }
    }

    private StudyGroupSourceCodeListResponse sourceCodes(Long studyGroupId) {
        return new StudyGroupSourceCodeListResponse(
                sourceCodeRepository.findStudyGroupSourceCodeSummaries(studyGroupId));
    }

    private String sourceKey(Long ownerUserId, String problemKey) {
        return ownerUserId + "\u0000" + problemKey;
    }

    private void deleteSourceCode(StudyGroupSourceCode sourceCode) {
        sourceCodeMemoRepository.findBySourceCodeIdAndDeletedAtIsNull(sourceCode.getId())
                .ifPresent(StudyGroupSourceCodeMemo::delete);
        sourceCodeCommentRepository.findBySourceCodeId(sourceCode.getId())
                .stream()
                .filter(comment -> !comment.isDeleted())
                .forEach(StudyGroupSourceCodeComment::delete);
        sourceCode.delete();
    }

    private void restoreSourceCode(StudyGroupSourceCode sourceCode) {
        sourceCode.restore();
        sourceCodeMemoRepository.findBySourceCodeId(sourceCode.getId())
                .filter(StudyGroupSourceCodeMemo::isDeleted)
                .ifPresent(StudyGroupSourceCodeMemo::restore);
        sourceCodeCommentRepository.findBySourceCodeId(sourceCode.getId())
                .stream()
                .filter(StudyGroupSourceCodeComment::isDeleted)
                .forEach(StudyGroupSourceCodeComment::restore);
    }

    private void assertOwner(Long userId, StudyGroupSourceCode sourceCode) {
        if (!sourceCode.getOwner().getId().equals(userId)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }

}
