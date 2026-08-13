package com.rest.server.domain.folder.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.folder.entity.Folder;

public interface FolderRepository extends JpaRepository<Folder, Long> {
}
