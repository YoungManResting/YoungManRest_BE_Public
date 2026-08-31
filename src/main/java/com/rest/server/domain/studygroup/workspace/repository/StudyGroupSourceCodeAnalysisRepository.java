package com.rest.server.domain.studygroup.workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeAnalysis;

public interface StudyGroupSourceCodeAnalysisRepository
        extends JpaRepository<StudyGroupSourceCodeAnalysis, Long> {

    List<StudyGroupSourceCodeAnalysis> findBySourceCodeIdAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(
            Long sourceCodeId);

    Optional<StudyGroupSourceCodeAnalysis> findBySourceCodeIdAndDeletedAtIsNull(Long sourceCodeId);
}
