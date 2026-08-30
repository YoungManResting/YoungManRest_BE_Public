package com.rest.server.domain.studygroup.workspace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeMemo;

public interface StudyGroupSourceCodeMemoRepository extends JpaRepository<StudyGroupSourceCodeMemo, Long> {

    Optional<StudyGroupSourceCodeMemo> findBySourceCodeIdAndDeletedAtIsNull(Long sourceCodeId);

    Optional<StudyGroupSourceCodeMemo> findBySourceCodeId(Long sourceCodeId);
}
