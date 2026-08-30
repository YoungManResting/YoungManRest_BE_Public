package com.rest.server.domain.studygroup.workspace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFolder;

public interface StudyGroupWorkspaceFolderRepository extends JpaRepository<StudyGroupWorkspaceFolder, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StudyGroupWorkspaceFolder> findFirstByStudyGroupIdAndParentIsNullAndDeletedAtIsNullOrderById(Long studyGroupId);
}
