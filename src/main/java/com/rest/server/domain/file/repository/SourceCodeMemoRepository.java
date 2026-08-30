package com.rest.server.domain.file.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.file.entity.SourceCodeMemo;

public interface SourceCodeMemoRepository extends JpaRepository<SourceCodeMemo, Long> {

    Optional<SourceCodeMemo> findBySourceCodeIdAndDeletedAtIsNull(Long sourceCodeId);
}
