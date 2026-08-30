package com.rest.server.domain.community.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.community.entity.CommunityPost;

public interface CommunityPostRepository extends JpaRepository<CommunityPost, Long> {

    List<CommunityPost> findTop20ByDeletedAtIsNullOrderByCreatedAtDesc();

    List<CommunityPost> findTop20ByBoardSlugAndDeletedAtIsNullOrderByCreatedAtDesc(String boardSlug);

    List<CommunityPost> findTop3ByDeletedAtIsNullOrderByViewCountDescCreatedAtDesc();

    Optional<CommunityPost> findByIdAndDeletedAtIsNull(Long id);

    boolean existsBySourceUrl(String sourceUrl);

    long countBySourceUrlIsNotNull();
}
