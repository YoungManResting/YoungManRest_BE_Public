package com.rest.server.domain.file.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.file.entity.SourceCode;

public interface SourceCodeRepository extends JpaRepository<SourceCode, Long> {

    @Query("""
            select sourceCode
            from SourceCode sourceCode
            join fetch sourceCode.owner owner
            where sourceCode.studyGroup.id = :studyGroupId
              and sourceCode.deletedAt is null
            order by sourceCode.problemKey, owner.id
            """)
    List<SourceCode> findStudyGroupSourceCodes(@Param("studyGroupId") Long studyGroupId);

    Optional<SourceCode> findByIdAndStudyGroupIdAndDeletedAtIsNull(Long id, Long studyGroupId);
}
