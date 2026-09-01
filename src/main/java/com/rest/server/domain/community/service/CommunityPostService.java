package com.rest.server.domain.community.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.community.entity.CommunityAttachment;
import com.rest.server.domain.community.entity.CommunityBoard;
import com.rest.server.domain.community.entity.CommunityPost;
import com.rest.server.domain.community.dto.response.CommunityPostListResponse;
import com.rest.server.domain.community.dto.response.CommunityPostDetailResponse;
import com.rest.server.domain.community.dto.response.CommunityPostResponse;
import com.rest.server.domain.community.exception.CommunityErrorCode;
import com.rest.server.domain.community.repository.CommunityAttachmentRepository;
import com.rest.server.domain.community.repository.CommunityBoardRepository;
import com.rest.server.domain.community.repository.CommunityCommentRepository;
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommunityPostService {

    private final CommunityBoardRepository communityBoardRepository;
    private final CommunityCommentRepository communityCommentRepository;
    private final CommunityPostRepository communityPostRepository;
    private final CommunityAttachmentRepository communityAttachmentRepository;
    private final UserRepository userRepository;
    private final CommunityImageService communityImageService;

    @Transactional(readOnly = true)
    public CommunityPostListResponse getPosts(String boardSlug, String query) {
        String normalizedQuery = query == null ? "" : query.trim();
        List<CommunityPost> posts;
        if (!normalizedQuery.isEmpty()) {
            String searchTitle = normalizedQuery.substring(0, Math.min(normalizedQuery.length(), 100));
            posts = boardSlug == null || boardSlug.isBlank()
                    ? communityPostRepository.findTop20ByTitleContainingIgnoreCaseAndDeletedAtIsNullOrderByCreatedAtDesc(searchTitle)
                    : communityPostRepository.findTop20ByBoardSlugAndTitleContainingIgnoreCaseAndDeletedAtIsNullOrderByCreatedAtDesc(
                            boardSlug,
                            searchTitle);
        } else {
            posts = boardSlug == null || boardSlug.isBlank()
                    ? communityPostRepository.findTop20ByDeletedAtIsNullOrderByCreatedAtDesc()
                    : communityPostRepository.findTop20ByBoardSlugAndDeletedAtIsNullOrderByCreatedAtDesc(boardSlug);
        }
        return postsResponse(posts);
    }

    @Transactional(readOnly = true)
    public CommunityPostListResponse getPopularPosts() {
        return postsResponse(communityPostRepository.findTop3ByDeletedAtIsNullOrderByViewCountDescCreatedAtDesc());
    }

    @Transactional(readOnly = true)
    public CommunityPostDetailResponse getPost(Long postId) {
        return communityPostRepository.findByIdAndDeletedAtIsNull(postId)
                .map(post -> CommunityPostDetailResponse.from(post, commentCount(post.getId())))
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_POST));
    }

    private CommunityPostListResponse postsResponse(List<CommunityPost> posts) {
        if (posts.isEmpty()) {
            return new CommunityPostListResponse(List.of());
        }
        Map<Long, Long> commentCounts = communityCommentRepository.countActiveByPostIdIn(
                        posts.stream().map(CommunityPost::getId).toList())
                .stream()
                .collect(Collectors.toMap(
                        CommunityCommentRepository.CommentCount::getPostId,
                        CommunityCommentRepository.CommentCount::getCount));
        return new CommunityPostListResponse(posts.stream()
                .map(post -> CommunityPostResponse.from(post, commentCounts.getOrDefault(post.getId(), 0L)))
                .toList());
    }

    private long commentCount(Long postId) {
        return communityCommentRepository.countActiveByPostIdIn(List.of(postId)).stream()
                .findFirst()
                .map(CommunityCommentRepository.CommentCount::getCount)
                .orElse(0L);
    }

    @Transactional
    public Long createPost(Long userId, Long boardId, String title, JsonNode content, List<Long> attachmentIds) {
        if (!content.has("content") || content.path("content").isEmpty()) {
            throw new RestApiException(CommunityErrorCode.EMPTY_CONTENT);
        }
        CommunityBoard board = communityBoardRepository.findByIdAndDeletedAtIsNull(boardId)
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_BOARD));
        List<Long> distinctAttachmentIds = attachmentIds == null
                ? List.of()
                : new LinkedHashSet<>(attachmentIds).stream().toList();
        List<CommunityAttachment> attachments = communityAttachmentRepository
                .findByIdInAndUploaderIdAndPostIsNullAndDeletedAtIsNull(distinctAttachmentIds, userId);
        if (attachments.size() != distinctAttachmentIds.size()) {
            throw new RestApiException(CommunityErrorCode.INVALID_ATTACHMENT);
        }
        communityImageService.assertUploaded(attachments);

        User author = userRepository.getReferenceById(userId);
        CommunityPost post = communityPostRepository.save(
                CommunityPost.create(board, author, title.trim(), content, false));
        attachments.forEach(attachment -> attachment.attachTo(post));
        return post.getId();
    }

    @Transactional
    public Long createImportedPost(Long userId, String title, JsonNode content, String sourceUrl) {
        if (communityPostRepository.existsBySourceUrl(sourceUrl)) {
            throw new IllegalStateException("Source URL has already been imported");
        }
        CommunityBoard board = communityBoardRepository.findBySlugAndDeletedAtIsNull("it")
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_BOARD));
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Configured crawler publisher does not exist"));
        CommunityPost post = CommunityPost.create(board, author, title.trim(), content, false);
        post.setSourceUrl(sourceUrl);
        return communityPostRepository.save(post).getId();
    }

    @Transactional
    public void increaseViewCount(Long postId) {
        communityPostRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_POST))
                .increaseViewCount();
    }
}
