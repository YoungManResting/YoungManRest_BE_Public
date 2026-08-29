package com.rest.server.domain.community.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.community.dto.response.CommunityCommentListResponse;
import com.rest.server.domain.community.dto.response.CommunityCommentResponse;
import com.rest.server.domain.community.entity.CommunityComment;
import com.rest.server.domain.community.entity.CommunityPost;
import com.rest.server.domain.community.exception.CommunityErrorCode;
import com.rest.server.domain.community.repository.CommunityCommentRepository;
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommunityCommentService {

    private final CommunityPostRepository communityPostRepository;
    private final CommunityCommentRepository communityCommentRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public CommunityCommentListResponse getComments(Long postId) {
        findPost(postId);
        return new CommunityCommentListResponse(communityCommentRepository
                .findByPostIdAndDeletedAtIsNullOrderByCreatedAtAsc(postId)
                .stream()
                .map(CommunityCommentResponse::from)
                .toList());
    }

    @Transactional
    public CommunityCommentResponse createComment(Long postId, Long userId, String content) {
        return createComment(postId, userId, content, null);
    }

    @Transactional
    public CommunityCommentResponse createComment(
            Long postId,
            Long userId,
            String content,
            Long parentCommentId) {
        CommunityPost post = findPost(postId);
        CommunityComment parent = parentCommentId == null ? null : findRootComment(parentCommentId, postId);
        User author = userRepository.getReferenceById(userId);
        CommunityComment comment = communityCommentRepository.save(
                CommunityComment.create(post, parent, author, content.trim()));
        return CommunityCommentResponse.from(comment);
    }

    @Transactional
    public CommunityCommentResponse updateComment(Long postId, Long commentId, Long userId, String content) {
        CommunityComment comment = findComment(commentId, postId);
        assertAuthor(comment, userId);
        comment.updateContent(content.trim());
        return CommunityCommentResponse.from(comment);
    }

    @Transactional
    public void deleteComment(Long postId, Long commentId, Long userId) {
        CommunityComment comment = findComment(commentId, postId);
        assertAuthor(comment, userId);
        communityCommentRepository.findByParentIdAndDeletedAtIsNull(commentId)
                .forEach(CommunityComment::delete);
        comment.delete();
    }

    private CommunityPost findPost(Long postId) {
        return communityPostRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_POST));
    }

    private CommunityComment findComment(Long commentId, Long postId) {
        return communityCommentRepository.findByIdAndPostIdAndDeletedAtIsNull(commentId, postId)
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_COMMENT));
    }

    private CommunityComment findRootComment(Long commentId, Long postId) {
        CommunityComment comment = findComment(commentId, postId);
        if (comment.getParent() != null) {
            throw new RestApiException(CommunityErrorCode.INVALID_COMMENT_PARENT);
        }
        return comment;
    }

    private void assertAuthor(CommunityComment comment, Long userId) {
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new RestApiException(CommunityErrorCode.FORBIDDEN);
        }
    }
}
