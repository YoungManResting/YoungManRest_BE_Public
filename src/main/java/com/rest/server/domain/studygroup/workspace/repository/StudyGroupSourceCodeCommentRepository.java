package com.rest.server.domain.studygroup.workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeComment;

public interface StudyGroupSourceCodeCommentRepository extends JpaRepository<StudyGroupSourceCodeComment, Long> {

    @Query("""
            select comment
            from StudyGroupSourceCodeComment comment
            join fetch comment.author
            where comment.sourceCode.id = :sourceCodeId
              and comment.deletedAt is null
            order by comment.createdAt, comment.id
            """)
    List<StudyGroupSourceCodeComment> findActiveCommentsBySourceCodeId(
            @Param("sourceCodeId") Long sourceCodeId);

    List<StudyGroupSourceCodeComment> findBySourceCodeId(Long sourceCodeId);

    Optional<StudyGroupSourceCodeComment> findByIdAndSourceCodeIdAndDeletedAtIsNull(
            Long id, Long sourceCodeId);
}
