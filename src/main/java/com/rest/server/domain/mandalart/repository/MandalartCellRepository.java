package com.rest.server.domain.mandalart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.mandalart.entity.MandalartCell;

public interface MandalartCellRepository extends JpaRepository<MandalartCell, Long> {

    List<MandalartCell> findByUserIdAndDeletedAtIsNullOrderByGridIndexAscCellIndexAsc(Long userId);
}
