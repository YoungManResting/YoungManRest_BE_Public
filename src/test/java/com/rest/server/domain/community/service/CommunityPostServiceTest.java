package com.rest.server.domain.community.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.community.entity.CommunityBoard;
import com.rest.server.domain.community.entity.CommunityPost;
import com.rest.server.domain.community.repository.CommunityAttachmentRepository;
import com.rest.server.domain.community.repository.CommunityBoardRepository;
import com.rest.server.domain.community.repository.CommunityCommentRepository;
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

class CommunityPostServiceTest {

    @Test
    void createsPostForActiveBoardAndAuthenticatedAuthor() throws Exception {
        CommunityBoardRepository boardRepository = mock(CommunityBoardRepository.class);
        CommunityCommentRepository commentRepository = mock(CommunityCommentRepository.class);
        CommunityPostRepository postRepository = mock(CommunityPostRepository.class);
        CommunityAttachmentRepository attachmentRepository = mock(CommunityAttachmentRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        CommunityImageService imageService = mock(CommunityImageService.class);
        CommunityBoard board = mock(CommunityBoard.class);
        User user = mock(User.class);
        CommunityPost savedPost = mock(CommunityPost.class);
        when(boardRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(board));
        when(attachmentRepository.findByIdInAndUploaderIdAndPostIsNullAndDeletedAtIsNull(List.of(), 7L))
                .thenReturn(List.of());
        when(userRepository.getReferenceById(7L)).thenReturn(user);
        when(postRepository.save(any(CommunityPost.class))).thenReturn(savedPost);
        when(savedPost.getId()).thenReturn(30L);

        CommunityPostService service = new CommunityPostService(
                boardRepository,
                commentRepository,
                postRepository,
                attachmentRepository,
                userRepository,
                imageService);

        Long postId = service.createPost(
                7L,
                1L,
                "테스트 글",
                new ObjectMapper().readTree("{\"type\":\"doc\",\"content\":[{\"type\":\"paragraph\"}]}"),
                List.of());

        assertThat(postId).isEqualTo(30L);
    }

    @Test
    void getsPostForDetailPage() {
        CommunityBoardRepository boardRepository = mock(CommunityBoardRepository.class);
        CommunityCommentRepository commentRepository = mock(CommunityCommentRepository.class);
        CommunityPostRepository postRepository = mock(CommunityPostRepository.class);
        CommunityAttachmentRepository attachmentRepository = mock(CommunityAttachmentRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        CommunityImageService imageService = mock(CommunityImageService.class);
        CommunityBoard board = mock(CommunityBoard.class);
        User author = mock(User.class);
        CommunityPost post = mock(CommunityPost.class);
        when(postRepository.findByIdAndDeletedAtIsNull(30L)).thenReturn(Optional.of(post));
        when(post.getId()).thenReturn(30L);
        when(post.getBoard()).thenReturn(board);
        when(post.getAuthor()).thenReturn(author);
        when(board.getSlug()).thenReturn("it");
        when(board.getName()).thenReturn("IT이슈");
        when(post.getTitle()).thenReturn("첫 번째 이미지가 있는 글");
        when(author.getNickname()).thenReturn("쉬는개발자");

        CommunityPostService service = new CommunityPostService(
                boardRepository,
                commentRepository,
                postRepository,
                attachmentRepository,
                userRepository,
                imageService);

        assertThat(service.getPost(30L).title()).isEqualTo("첫 번째 이미지가 있는 글");
    }
}
