package com.rest.server.domain.studygroup.workspace.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeMemoUpdateRequest;
import com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeProblemRequest;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationStateResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeMemoResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeItem;
import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeListResponse;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeMemo;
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
    private final StudyGroupWorkspaceFolderRepository folderRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;
    private final StudyGroupCollaborationTokenService collaborationTokenService;

    @Value("${app.collaboration.websocket-url}")
    private String webSocketUrl;

    @Value("${app.collaboration.internal-secret}")
    private String internalSecret;

    @Transactional(readOnly = true)
    public StudyGroupSourceCodeListResponse getSourceCodes(Long userId, Long studyGroupId) {
        assertActiveMember(userId, studyGroupId);
        return sourceCodes(studyGroupId);
    }

    @Transactional
    public StudyGroupSourceCodeListResponse syncSourceCodes(
            Long userId,
            Long studyGroupId,
            List<SourceCodeProblemRequest> problems) {
        assertActiveMember(userId, studyGroupId);
        var rootFolder = folderRepository
                .findFirstByStudyGroupIdAndParentIsNullAndDeletedAtIsNullOrderById(studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_STUDY_GROUP));
        List<StudyGroupMember> members = studyGroupMemberRepository
                .findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByJoinedAtAsc(
                        studyGroupId, StudyGroupMemberStatus.ACTIVE);
        Map<String, StudyGroupSourceCodeItem> existingSources = new HashMap<>();
        for (StudyGroupSourceCodeItem sourceCode
                : sourceCodeRepository.findStudyGroupSourceCodeSummaries(studyGroupId)) {
            existingSources.put(sourceKey(sourceCode.ownerUserId(), sourceCode.problemKey()), sourceCode);
        }

        for (SourceCodeProblemRequest problem : problems) {
            for (StudyGroupMember member : members) {
                String key = sourceKey(member.getUser().getId(), problem.problemKey());
                StudyGroupSourceCodeItem sourceCode = existingSources.get(key);
                if (sourceCode == null) {
                    StudyGroupSourceCode createdSourceCode = sourceCodeRepository.save(StudyGroupSourceCode.create(
                            rootFolder,
                            member.getUser().getNickname(),
                            rootFolder.getStudyGroup(),
                            member.getUser(),
                            problem.problemKey(),
                            problem.problemTitle(),
                            "JAVA",
                            JAVA_TEMPLATE));
                    existingSources.put(key, new StudyGroupSourceCodeItem(
                            createdSourceCode.getId(),
                            member.getUser().getId(),
                            member.getUser().getNickname(),
                            problem.problemKey(),
                            problem.problemTitle(),
                            "JAVA",
                            false));
                } else if (!sourceCode.problemTitle().equals(problem.problemTitle())) {
                    sourceCodeRepository.updateProblemTitle(sourceCode.sourceCodeId(), problem.problemTitle());
                    existingSources.put(key, new StudyGroupSourceCodeItem(
                            sourceCode.sourceCodeId(),
                            sourceCode.ownerUserId(),
                            sourceCode.ownerNickname(),
                            sourceCode.problemKey(),
                            problem.problemTitle(),
                            sourceCode.language(),
                            sourceCode.completed()));
                }
            }
        }
        sourceCodeRepository.flush();
        return sourceCodes(studyGroupId);
    }

    @Transactional
    public void updateLanguage(Long userId, Long studyGroupId, Long sourceCodeId, String language) {
        assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = findSourceCode(studyGroupId, sourceCodeId);
        assertOwner(userId, sourceCode);
        sourceCode.updateLanguage(language);
    }

    @Transactional(readOnly = true)
    public SourceCodeMemoResponse getMemo(Long userId, Long studyGroupId, Long sourceCodeId) {
        assertActiveMember(userId, studyGroupId);
        findSourceCode(studyGroupId, sourceCodeId);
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
        assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = findSourceCode(studyGroupId, sourceCodeId);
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
        assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = findSourceCode(studyGroupId, sourceCodeId);
        assertOwner(userId, sourceCode);
        StudyGroupSourceCodeMemo memo = sourceCodeMemoRepository
                .findBySourceCodeIdAndDeletedAtIsNull(sourceCodeId)
                .orElseGet(() -> sourceCodeMemoRepository.save(StudyGroupSourceCodeMemo.create(sourceCode)));
        memo.updateCompleted(completed);
    }

    @Transactional(readOnly = true)
    public CollaborationTicketResponse createTicket(Long userId, Long studyGroupId, Long sourceCodeId) {
        assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = findSourceCode(studyGroupId, sourceCodeId);
        String access = sourceCode.getOwner().getId().equals(userId) ? "write" : "read";
        return new CollaborationTicketResponse(
                webSocketUrl,
                "source-" + sourceCodeId,
                collaborationTokenService.createToken(
                        userId, studyGroupId, "source", sourceCodeId, access));
    }

    @Transactional(readOnly = true)
    public CollaborationStateResponse getState(String providedSecret, Long sourceCodeId) {
        assertInternalSecret(providedSecret);
        StudyGroupSourceCode sourceCode = sourceCodeRepository.findById(sourceCodeId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
        String state = sourceCode.getYjsState() == null
                ? ""
                : Base64.getEncoder().encodeToString(sourceCode.getYjsState());
        return new CollaborationStateResponse(state, sourceCode.getName(), sourceCode.getContent());
    }

    @Transactional
    public void updateState(String providedSecret, Long sourceCodeId, String state, String content) {
        assertInternalSecret(providedSecret);
        StudyGroupSourceCode sourceCode = sourceCodeRepository.findById(sourceCodeId)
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

    private StudyGroupSourceCode findSourceCode(Long studyGroupId, Long sourceCodeId) {
        return sourceCodeRepository.findByIdAndStudyGroupIdAndDeletedAtIsNull(sourceCodeId, studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
    }

    private String sourceKey(Long ownerUserId, String problemKey) {
        return ownerUserId + "\u0000" + problemKey;
    }

    private void assertOwner(Long userId, StudyGroupSourceCode sourceCode) {
        if (!sourceCode.getOwner().getId().equals(userId)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
    }

    private void assertActiveMember(Long userId, Long studyGroupId) {
        var member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.FORBIDDEN));
        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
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
