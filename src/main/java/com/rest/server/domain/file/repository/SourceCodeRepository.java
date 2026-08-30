package com.rest.server.domain.file.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.file.dto.response.StudyGroupSourceCodeItem;
import com.rest.server.domain.file.entity.SourceCode;

public interface SourceCodeRepository extends JpaRepository<SourceCode, Long> {

    @Query("""
            select new com.rest.server.domain.file.dto.response.StudyGroupSourceCodeItem(
                sourceCode.id,
                owner.id,
                owner.nickname,
                sourceCode.problemKey,
                sourceCode.problemTitle,
                sourceCode.language,
                coalesce(memo.completed, false)
            )
            from SourceCode sourceCode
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
            update SourceCode sourceCode
            set sourceCode.problemTitle = :problemTitle
            where sourceCode.id = :sourceCodeId
              and sourceCode.deletedAt is null
            """)
    int updateProblemTitle(
            @Param("sourceCodeId") Long sourceCodeId,
            @Param("problemTitle") String problemTitle);

    Optional<SourceCode> findByIdAndStudyGroupIdAndDeletedAtIsNull(Long id, Long studyGroupId);
}
