package com.rest.server.domain.community.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.community.dto.request.CommunityImagePresignRequest;
import com.rest.server.domain.community.dto.request.CommunityCommentCreateRequest;
import com.rest.server.domain.community.dto.request.CommunityCommentUpdateRequest;
import com.rest.server.domain.community.dto.request.CommunityPostCreateRequest;
import com.rest.server.domain.community.dto.response.CommunityBoardListResponse;
import com.rest.server.domain.community.dto.response.CommunityCommentListResponse;
import com.rest.server.domain.community.dto.response.CommunityCommentResponse;
import com.rest.server.domain.community.dto.response.CommunityImageUploadResponse;
import com.rest.server.domain.community.dto.response.CommunityPostCreateResponse;
import com.rest.server.domain.community.dto.response.CommunityPostDetailResponse;
import com.rest.server.domain.community.dto.response.CommunityPostListResponse;
import com.rest.server.domain.community.exception.CommunityErrorCode;
import com.rest.server.domain.community.service.CommunityBoardService;
import com.rest.server.domain.community.service.CommunityCommentService;
import com.rest.server.domain.community.service.CommunityImageService;
import com.rest.server.domain.community.service.CommunityPostService;
import com.rest.server.domain.community.service.CommunityPostSeoService;
import com.rest.server.global.exception.RestApiException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CommunityBoardController {

    private final CommunityBoardService communityBoardService;
    private final CommunityCommentService communityCommentService;
    private final CommunityPostService communityPostService;
    private final CommunityPostSeoService communityPostSeoService;
    private final CommunityImageService communityImageService;

    @GetMapping("/api/community/boards")
    public CommunityBoardListResponse getBoards() {
        return communityBoardService.getBoards();
    }

    @GetMapping("/api/community/posts")
    public CommunityPostListResponse getPosts(
            @RequestParam(required = false) String boardSlug,
            @RequestParam(required = false) String q) {
        return communityPostService.getPosts(boardSlug, q);
    }

    @GetMapping("/api/community/posts/popular")
    public CommunityPostListResponse getPopularPosts() {
        return communityPostService.getPopularPosts();
    }

    @GetMapping("/api/community/posts/{postId}")
    public CommunityPostDetailResponse getPost(@PathVariable Long postId) {
        return communityPostService.getPost(postId);
    }

    @GetMapping("/api/community/posts/{postId}/comments")
    public CommunityCommentListResponse getComments(@PathVariable Long postId) {
        return communityCommentService.getComments(postId);
    }

    @PostMapping("/api/community/posts/{postId}/comments")
    public ResponseEntity<CommunityCommentResponse> createComment(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long postId,
            @RequestBody @Valid CommunityCommentCreateRequest request) {
        return ResponseEntity.status(201).body(communityCommentService.createComment(
                postId,
                requireUserId(principal),
                request.content(),
                request.parentCommentId()));
    }

    @PatchMapping("/api/community/posts/{postId}/comments/{commentId}")
    public CommunityCommentResponse updateComment(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @RequestBody @Valid CommunityCommentUpdateRequest request) {
        return communityCommentService.updateComment(
                postId,
                commentId,
                requireUserId(principal),
                request.content());
    }

    @DeleteMapping("/api/community/posts/{postId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long postId,
            @PathVariable Long commentId) {
        communityCommentService.deleteComment(postId, commentId, requireUserId(principal));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/community/posts")
    public ResponseEntity<CommunityPostCreateResponse> createPost(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid CommunityPostCreateRequest request) {
        Long postId = communityPostService.createPost(
                requireUserId(principal),
                request.boardId(),
                request.title(),
                request.content(),
                request.attachmentIds());
        communityPostSeoService.generateAndSave(postId);
        return ResponseEntity.status(201).body(new CommunityPostCreateResponse(postId));
    }

    @PostMapping("/api/community/posts/{postId}/views")
    public ResponseEntity<Void> increaseViewCount(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @PathVariable Long postId) {
        requireUserId(principal);
        communityPostService.increaseViewCount(postId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/community/images/presign")
    public ResponseEntity<CommunityImageUploadResponse> createImageUploadUrl(
            @AuthenticationPrincipal ApplicationUserPrincipal principal,
            @RequestBody @Valid CommunityImagePresignRequest request) {
        return ResponseEntity.status(201).body(communityImageService.createPresignedUpload(
                requireUserId(principal), request.contentType(), request.fileSize()));
    }

    private Long requireUserId(ApplicationUserPrincipal principal) {
        if (principal == null || principal.userId() == null) {
            throw new RestApiException(CommunityErrorCode.UNAUTHENTICATED);
        }
        return principal.userId();
    }
}
