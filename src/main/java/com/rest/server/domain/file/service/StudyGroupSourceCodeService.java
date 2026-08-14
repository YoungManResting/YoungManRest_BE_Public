package com.rest.server.domain.file.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.file.dto.request.SourceCodeProblemRequest;
import com.rest.server.domain.file.dto.response.CollaborationStateResponse;
import com.rest.server.domain.file.dto.response.CollaborationTicketResponse;
import com.rest.server.domain.file.dto.response.StudyGroupSourceCodeItem;
import com.rest.server.domain.file.dto.response.StudyGroupSourceCodeListResponse;
import com.rest.server.domain.file.entity.SourceCode;
import com.rest.server.domain.file.repository.SourceCodeRepository;
import com.rest.server.domain.folder.repository.FolderRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyGroupSourceCodeService {

    private static final Set<String> LANGUAGES = Set.of("JAVA", "PYTHON");
    private static final String JAVA_TEMPLATE = "public class Solution {\n    public static void main(String[] args) {\n    }\n}\n";

    private final SourceCodeRepository sourceCodeRepository;
    private final FolderRepository folderRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;
    private final CollaborationTokenService collaborationTokenService;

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
        Map<String, SourceCode> existingSources = new HashMap<>();
        for (SourceCode sourceCode : sourceCodeRepository.findStudyGroupSourceCodes(studyGroupId)) {
            existingSources.put(sourceKey(sourceCode.getOwner().getId(), sourceCode.getProblemKey()), sourceCode);
        }

        for (SourceCodeProblemRequest problem : problems) {
            for (StudyGroupMember member : members) {
                String key = sourceKey(member.getUser().getId(), problem.problemKey());
                SourceCode sourceCode = existingSources.get(key);
                if (sourceCode == null) {
                    sourceCode = sourceCodeRepository.save(SourceCode.create(
                            rootFolder,
                            member.getUser().getNickname(),
                            rootFolder.getStudyGroup(),
                            member.getUser(),
                            problem.problemKey(),
                            problem.problemTitle(),
                            "JAVA",
                            JAVA_TEMPLATE));
                    existingSources.put(key, sourceCode);
                } else if (!sourceCode.getProblemTitle().equals(problem.problemTitle())) {
                    sourceCode.updateProblemTitle(problem.problemTitle());
                }
            }
        }
        sourceCodeRepository.flush();
        return sourceCodes(studyGroupId);
    }

    @Transactional
    public void updateLanguage(Long userId, Long studyGroupId, Long sourceCodeId, String language) {
        assertActiveMember(userId, studyGroupId);
        if (!LANGUAGES.contains(language)) {
            throw new IllegalArgumentException("지원하지 않는 소스 코드 언어입니다.");
        }
        SourceCode sourceCode = findSourceCode(studyGroupId, sourceCodeId);
        assertOwner(userId, sourceCode);
        sourceCode.updateLanguage(language);
    }

    @Transactional(readOnly = true)
    public CollaborationTicketResponse createTicket(Long userId, Long studyGroupId, Long sourceCodeId) {
        assertActiveMember(userId, studyGroupId);
        SourceCode sourceCode = findSourceCode(studyGroupId, sourceCodeId);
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
        SourceCode sourceCode = sourceCodeRepository.findById(sourceCodeId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
        String state = sourceCode.getYjsState() == null
                ? ""
                : Base64.getEncoder().encodeToString(sourceCode.getYjsState());
        return new CollaborationStateResponse(state, sourceCode.getName(), sourceCode.getContent());
    }

    @Transactional
    public void updateState(String providedSecret, Long sourceCodeId, String state, String content) {
        assertInternalSecret(providedSecret);
        SourceCode sourceCode = sourceCodeRepository.findById(sourceCodeId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
        sourceCode.updateYjsState(Base64.getDecoder().decode(state));
        if (content != null) {
            sourceCode.updateContent(content);
        }
    }

    private StudyGroupSourceCodeListResponse sourceCodes(Long studyGroupId) {
        return new StudyGroupSourceCodeListResponse(sourceCodeRepository.findStudyGroupSourceCodes(studyGroupId)
                .stream()
                .map(StudyGroupSourceCodeItem::from)
                .toList());
    }

    private SourceCode findSourceCode(Long studyGroupId, Long sourceCodeId) {
        return sourceCodeRepository.findByIdAndStudyGroupIdAndDeletedAtIsNull(sourceCodeId, studyGroupId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
    }

    private String sourceKey(Long ownerUserId, String problemKey) {
        return ownerUserId + "\u0000" + problemKey;
    }

    private void assertOwner(Long userId, SourceCode sourceCode) {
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
