package com.rest.server.domain.community.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.rest.server.domain.community.repository.CommunityCommentRepository;
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.domain.community.entity.CommunityPost;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

class CommunityCommentServiceTest {

    @Test
    void createsTrimmedCommentForActivePost() {
        CommunityPostRepository postRepository = mock(CommunityPostRepository.class);
        CommunityCommentRepository commentRepository = mock(CommunityCommentRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        CommunityPost post = mock(CommunityPost.class);
        User author = mock(User.class);
        when(postRepository.findByIdAndDeletedAtIsNull(30L)).thenReturn(Optional.of(post));
        when(userRepository.getReferenceById(7L)).thenReturn(author);
        when(author.getNickname()).thenReturn("쉬는개발자");
        when(commentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CommunityCommentService service = new CommunityCommentService(
                postRepository,
                commentRepository,
                userRepository);

        var comment = service.createComment(30L, 7L, "  반갑습니다.  ");

        assertThat(comment.content()).isEqualTo("반갑습니다.");
        assertThat(comment.authorNickname()).isEqualTo("쉬는개발자");
    }
}
