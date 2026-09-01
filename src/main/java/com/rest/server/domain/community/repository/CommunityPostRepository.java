package com.rest.server.domain.community.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.community.entity.CommunityPost;

public interface CommunityPostRepository extends JpaRepository<CommunityPost, Long> {

    @EntityGraph(attributePaths = { "board", "author" })
    List<CommunityPost> findTop20ByDeletedAtIsNullOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = { "board", "author" })
    List<CommunityPost> findTop20ByBoardSlugAndDeletedAtIsNullOrderByCreatedAtDesc(String boardSlug);

    @EntityGraph(attributePaths = { "board", "author" })
    List<CommunityPost> findTop20ByTitleContainingIgnoreCaseAndDeletedAtIsNullOrderByCreatedAtDesc(String title);

    @EntityGraph(attributePaths = { "board", "author" })
    List<CommunityPost> findTop20ByBoardSlugAndTitleContainingIgnoreCaseAndDeletedAtIsNullOrderByCreatedAtDesc(
            String boardSlug,
            String title);

    @EntityGraph(attributePaths = { "board", "author" })
    List<CommunityPost> findTop3ByDeletedAtIsNullOrderByViewCountDescCreatedAtDesc();

    @EntityGraph(attributePaths = { "board", "author" })
    Optional<CommunityPost> findByIdAndDeletedAtIsNull(Long id);

    boolean existsBySourceUrl(String sourceUrl);

    long countBySourceUrlIsNotNull();
}
