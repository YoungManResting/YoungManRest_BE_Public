package com.rest.server.domain.community.service;

import java.util.LinkedHashSet;
import java.util.List;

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
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommunityPostService {

    private final CommunityBoardRepository communityBoardRepository;
    private final CommunityPostRepository communityPostRepository;
    private final CommunityAttachmentRepository communityAttachmentRepository;
    private final UserRepository userRepository;
    private final CommunityImageService communityImageService;

    @Transactional(readOnly = true)
    public CommunityPostListResponse getPosts(String boardSlug) {
        List<CommunityPost> posts = boardSlug == null || boardSlug.isBlank()
                ? communityPostRepository.findTop20ByDeletedAtIsNullOrderByCreatedAtDesc()
                : communityPostRepository.findTop20ByBoardSlugAndDeletedAtIsNullOrderByCreatedAtDesc(boardSlug);
        return new CommunityPostListResponse(posts.stream().map(CommunityPostResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public CommunityPostListResponse getPopularPosts() {
        return new CommunityPostListResponse(communityPostRepository
                .findTop3ByDeletedAtIsNullOrderByViewCountDescCreatedAtDesc()
                .stream()
                .map(CommunityPostResponse::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public CommunityPostDetailResponse getPost(Long postId) {
        return communityPostRepository.findByIdAndDeletedAtIsNull(postId)
                .map(CommunityPostDetailResponse::from)
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_POST));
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
