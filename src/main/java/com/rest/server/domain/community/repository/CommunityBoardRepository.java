package com.rest.server.domain.community.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.community.entity.CommunityBoard;

public interface CommunityBoardRepository extends JpaRepository<CommunityBoard, Long> {

    List<CommunityBoard> findByDeletedAtIsNullOrderByDisplayOrderAsc();

    Optional<CommunityBoard> findByIdAndDeletedAtIsNull(Long id);

    Optional<CommunityBoard> findBySlugAndDeletedAtIsNull(String slug);
}
