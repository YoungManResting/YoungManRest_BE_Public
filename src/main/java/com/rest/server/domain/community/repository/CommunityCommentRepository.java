package com.rest.server.domain.community.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.community.entity.CommunityComment;

public interface CommunityCommentRepository extends JpaRepository<CommunityComment, Long> {

    List<CommunityComment> findByPostIdAndDeletedAtIsNullOrderByCreatedAtAsc(Long postId);

    Optional<CommunityComment> findByIdAndPostIdAndDeletedAtIsNull(Long id, Long postId);

    List<CommunityComment> findByParentIdAndDeletedAtIsNull(Long parentId);
}
