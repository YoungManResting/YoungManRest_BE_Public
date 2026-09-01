package com.rest.server.domain.community.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.community.entity.CommunityComment;

public interface CommunityCommentRepository extends JpaRepository<CommunityComment, Long> {

    @EntityGraph(attributePaths = { "author", "parent" })
    List<CommunityComment> findByPostIdAndDeletedAtIsNullOrderByCreatedAtAsc(Long postId);

    Optional<CommunityComment> findByIdAndPostIdAndDeletedAtIsNull(Long id, Long postId);

    List<CommunityComment> findByParentIdAndDeletedAtIsNull(Long parentId);

    @Query("""
            select comment.post.id as postId, count(comment) as count
            from CommunityComment comment
            where comment.post.id in :postIds and comment.deletedAt is null
            group by comment.post.id
            """)
    List<CommentCount> countActiveByPostIdIn(@Param("postIds") List<Long> postIds);

    interface CommentCount {
        Long getPostId();

        long getCount();
    }
}
