package com.rest.server.domain.studygroup.workspace.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.workspace.dto.response.SourceCodeAnalysisResponse;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeAnalysis;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeAnalysisRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SourceCodeAnalysisPersistenceService {

    private final StudyGroupSourceCodeRepository sourceCodeRepository;
    private final StudyGroupSourceCodeAnalysisRepository analysisRepository;

    @Transactional
    public SourceCodeAnalysisResponse save(
            Long studyGroupId,
            Long sourceCodeId,
            String sourceContent,
            SourceCodeAnalysisAiClient.Result result) {
        StudyGroupSourceCode sourceCode = sourceCodeRepository
                .findForAnalysisVersion(studyGroupId, sourceCodeId)
                .orElseThrow(() -> new RestApiException(StudyGroupErrorCode.NOT_FOUND_SOURCE_CODE));
        StudyGroupSourceCodeAnalysis analysis = analysisRepository
                .findBySourceCodeIdAndDeletedAtIsNull(sourceCodeId)
                .orElseGet(() -> StudyGroupSourceCodeAnalysis.create(
                        sourceCode,
                        1,
                        sourceContent,
                        SourceCodeAnalysisAiClient.MODEL,
                        result.title(),
                        result.summary(),
                        result.timeComplexity(),
                        result.spaceComplexity(),
                        result.mermaidCode()));
        analysis.updateLatest(
                sourceContent,
                SourceCodeAnalysisAiClient.MODEL,
                result.title(),
                result.summary(),
                result.timeComplexity(),
                result.spaceComplexity(),
                result.mermaidCode());
        analysis = analysisRepository.save(analysis);
        return SourceCodeAnalysisResponse.from(analysis);
    }
}
