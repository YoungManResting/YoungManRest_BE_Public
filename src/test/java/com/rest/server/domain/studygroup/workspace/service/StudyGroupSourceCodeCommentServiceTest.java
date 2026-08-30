package com.rest.server.domain.studygroup.workspace.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeComment;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeCommentRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class StudyGroupSourceCodeCommentServiceTest {

    @Mock
    private StudyGroupWorkspaceAccessService workspaceAccessService;

    @Mock
    private StudyGroupSourceCodeCommentRepository commentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudyGroupCollaborationTokenService collaborationTokenService;

    @Mock
    private StudyGroupCollaborationInternalAccessService collaborationInternalAccessService;

    @InjectMocks
    private StudyGroupSourceCodeCommentService commentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(commentService, "webSocketUrl", "wss://collab.example.com");
    }

    @Test
    void createsTrimmedCommentForAnActiveMember() {
        StudyGroupSourceCode sourceCode = mock(StudyGroupSourceCode.class);
        User author = mock(User.class);
        doNothing().when(workspaceAccessService).assertActiveMember(1L, 10L);
        when(workspaceAccessService.getSourceCode(10L, 20L)).thenReturn(sourceCode);
        when(userRepository.getReferenceById(1L)).thenReturn(author);
        when(commentRepository.save(any(StudyGroupSourceCodeComment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        commentService.createComment(1L, 10L, 20L, "  확인했습니다.  ");

        ArgumentCaptor<StudyGroupSourceCodeComment> captor = ArgumentCaptor.forClass(
                StudyGroupSourceCodeComment.class);
        verify(commentRepository).save(captor.capture());
        assertThat(captor.getValue().getContent()).isEqualTo("확인했습니다.");
        assertThat(captor.getValue().getSourceCode()).isSameAs(sourceCode);
        assertThat(captor.getValue().getAuthor()).isSameAs(author);
    }

    @Test
    void rejectsAnUpdateByAnotherMember() {
        StudyGroupSourceCodeComment comment = mock(StudyGroupSourceCodeComment.class);
        User author = mock(User.class);
        when(author.getId()).thenReturn(1L);
        when(comment.getAuthor()).thenReturn(author);
        doNothing().when(workspaceAccessService).assertActiveMember(2L, 10L);
        when(commentRepository.findByIdAndSourceCodeIdAndDeletedAtIsNull(30L, 20L))
                .thenReturn(Optional.of(comment));

        assertThatThrownBy(() -> commentService.updateComment(2L, 10L, 20L, 30L, "변경"))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(StudyGroupErrorCode.FORBIDDEN);
    }

    @Test
    void createsAnIsolatedWriteTicketForEveryActiveMember() {
        doNothing().when(workspaceAccessService).assertActiveMember(2L, 10L);
        when(collaborationTokenService.createToken(2L, 10L, "source-comment", 20L, "write"))
                .thenReturn("comment-ticket");

        var ticket = commentService.createTicket(2L, 10L, 20L);

        assertThat(ticket.webSocketUrl()).isEqualTo("wss://collab.example.com");
        assertThat(ticket.documentName()).isEqualTo("source-comment-20");
        assertThat(ticket.token()).isEqualTo("comment-ticket");
    }
}
