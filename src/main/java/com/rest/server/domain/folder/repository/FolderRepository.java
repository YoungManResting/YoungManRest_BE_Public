package com.rest.server.domain.folder.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

import com.rest.server.domain.folder.entity.Folder;

public interface FolderRepository extends JpaRepository<Folder, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Folder> findFirstByStudyGroupIdAndParentIsNullAndDeletedAtIsNullOrderById(Long studyGroupId);
}
