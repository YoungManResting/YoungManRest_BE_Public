package com.rest.server.domain.studygroup.workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeItem;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;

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

    @Modifying
    @Query("""
            update StudyGroupSourceCode sourceCode
            set sourceCode.problemTitle = :problemTitle
            where sourceCode.id = :sourceCodeId
              and sourceCode.deletedAt is null
            """)
    int updateProblemTitle(
            @Param("sourceCodeId") Long sourceCodeId,
            @Param("problemTitle") String problemTitle);

    Optional<StudyGroupSourceCode> findByIdAndStudyGroupIdAndDeletedAtIsNull(Long id, Long studyGroupId);
}
