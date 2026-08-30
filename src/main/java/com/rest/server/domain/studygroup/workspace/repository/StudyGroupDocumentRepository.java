package com.rest.server.domain.studygroup.workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupDocument;

public interface StudyGroupDocumentRepository extends JpaRepository<StudyGroupDocument, Long> {

    @Query("""
            select document
            from StudyGroupDocument document
            join fetch document.folder folder
            where folder.studyGroup.id = :studyGroupId
              and document.name in ('README.md', '일정.md')
              and document.deletedAt is null
              and folder.deletedAt is null
            order by document.id
            """)
    List<StudyGroupDocument> findStudyGroupDocuments(@Param("studyGroupId") Long studyGroupId);

    @Query("""
            select document
            from StudyGroupDocument document
            join fetch document.folder folder
            where document.id = :documentId
              and folder.studyGroup.id = :studyGroupId
              and document.deletedAt is null
              and folder.deletedAt is null
            """)
    Optional<StudyGroupDocument> findStudyGroupDocument(
            @Param("studyGroupId") Long studyGroupId,
            @Param("documentId") Long documentId);

    @Query("""
            select document
            from StudyGroupDocument document
            join fetch document.folder folder
            where folder.studyGroup.id = :studyGroupId
              and document.name = '일정.md'
              and document.deletedAt is null
              and folder.deletedAt is null
            """)
    Optional<StudyGroupDocument> findScheduleDocument(@Param("studyGroupId") Long studyGroupId);
}
