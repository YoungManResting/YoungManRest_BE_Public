package com.rest.server.domain.studygroup.workspace.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeAnalysisListResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeAnalysisResponse;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeAnalysisUsageResponse;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeAnalysisRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SourceCodeAnalysisService {

    private final StudyGroupWorkspaceAccessService workspaceAccessService;
    private final StudyGroupSourceCodeAnalysisRepository analysisRepository;
    private final SourceCodeAnalysisAiClient aiClient;
    private final SourceCodeAnalysisUsageService usageService;
    private final SourceCodeAnalysisPersistenceService persistenceService;

    public SourceCodeAnalysisResponse analyze(
            Long userId,
            Long studyGroupId,
            Long sourceCodeId,
            String sourceContent) {
        StudyGroupSourceCode sourceCode = requireOwnedSourceCode(userId, studyGroupId, sourceCodeId);
        long usageId = usageService.reserve(userId, sourceCodeId);
        try {
            SourceCodeAnalysisAiClient.Analysis analysis = aiClient.analyze(sourceCode.getLanguage(), sourceContent);
            usageService.complete(usageId, analysis.usage());
            return persistenceService.save(studyGroupId, sourceCodeId, sourceContent, analysis.result());
        } catch (RuntimeException exception) {
            usageService.fail(usageId);
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public SourceCodeAnalysisUsageResponse getUsage(Long userId, Long studyGroupId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        return usageService.getUsage(userId);
    }

    @Transactional(readOnly = true)
    public SourceCodeAnalysisListResponse getAnalyses(Long userId, Long studyGroupId, Long sourceCodeId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        return new SourceCodeAnalysisListResponse(analysisRepository
                .findBySourceCodeIdAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(sourceCodeId)
                .stream()
                .map(SourceCodeAnalysisResponse::from)
                .toList());
    }

    @Transactional(readOnly = true)
    protected StudyGroupSourceCode requireOwnedSourceCode(Long userId, Long studyGroupId, Long sourceCodeId) {
        workspaceAccessService.assertActiveMember(userId, studyGroupId);
        StudyGroupSourceCode sourceCode = workspaceAccessService.getSourceCode(studyGroupId, sourceCodeId);
        if (!sourceCode.getOwner().getId().equals(userId)) {
            throw new RestApiException(StudyGroupErrorCode.FORBIDDEN);
        }
        return sourceCode;
    }
}
