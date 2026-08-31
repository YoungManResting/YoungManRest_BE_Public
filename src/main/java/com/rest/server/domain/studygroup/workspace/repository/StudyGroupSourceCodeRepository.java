package com.rest.server.domain.studygroup.workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeItem;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import jakarta.persistence.LockModeType;

public interface StudyGroupSourceCodeRepository extends JpaRepository<StudyGroupSourceCode, Long> {

    @Query("""
            select new com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeItem(
                sourceCode.id,
                owner.id,
                owner.nickname,
                sourceCode.problemKey,
                sourceCode.problemTitle,
                sourceCode.language,
                coalesce(memo.completed, false)
            )
            from StudyGroupSourceCode sourceCode
            join sourceCode.owner owner
            left join sourceCode.memo memo
            where sourceCode.studyGroup.id = :studyGroupId
              and sourceCode.deletedAt is null
            order by sourceCode.problemKey, owner.id
            """)
    List<StudyGroupSourceCodeItem> findStudyGroupSourceCodeSummaries(
            @Param("studyGroupId") Long studyGroupId);

    @Query("""
            select sourceCode
            from StudyGroupSourceCode sourceCode
            join fetch sourceCode.owner
            where sourceCode.studyGroup.id = :studyGroupId
            """)
    List<StudyGroupSourceCode> findAllByStudyGroupIdIncludingDeleted(
            @Param("studyGroupId") Long studyGroupId);

    Optional<StudyGroupSourceCode> findByIdAndStudyGroupIdAndDeletedAtIsNull(Long id, Long studyGroupId);

    Optional<StudyGroupSourceCode> findByIdAndDeletedAtIsNull(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select sourceCode
            from StudyGroupSourceCode sourceCode
            where sourceCode.id = :sourceCodeId
              and sourceCode.studyGroup.id = :studyGroupId
              and sourceCode.deletedAt is null
            """)
    Optional<StudyGroupSourceCode> findForAnalysisVersion(
            @Param("studyGroupId") Long studyGroupId,
            @Param("sourceCodeId") Long sourceCodeId);
}
