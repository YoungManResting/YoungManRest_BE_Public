package com.rest.server.domain.studygroup.workspace.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

import java.util.Base64;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.studygroup.workspace.entity.StudyGroupDocument;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupDocumentRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class StudyGroupDocumentServiceTest {

    @Mock
    private StudyGroupDocumentRepository documentRepository;

    @Mock
    private StudyGroupMemberRepository studyGroupMemberRepository;

    @Mock
    private StudyGroupCollaborationTokenService collaborationTokenService;

    @InjectMocks
    private StudyGroupDocumentService documentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(documentService, "webSocketUrl", "wss://collab.example.com");
        ReflectionTestUtils.setField(documentService, "internalSecret", "internal-secret");
    }

    @Test
    void createsShortLivedTicketForActiveMemberAndRequestedDocument() {
        StudyGroupMember membership = mock(StudyGroupMember.class);
        StudyGroupDocument document = mock(StudyGroupDocument.class);
        when(membership.getStatus()).thenReturn(StudyGroupMemberStatus.ACTIVE);
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(membership));
        when(documentRepository.findStudyGroupDocument(10L, 20L)).thenReturn(Optional.of(document));
        when(collaborationTokenService.createToken(1L, 10L, "document", 20L, "write"))
                .thenReturn("ticket");

        var ticket = documentService.createTicket(1L, 10L, 20L);

        assertThat(ticket.webSocketUrl()).isEqualTo("wss://collab.example.com");
        assertThat(ticket.documentName()).isEqualTo("document-20");
        assertThat(ticket.token()).isEqualTo("ticket");
    }

    @Test
    void rejectsTicketForInactiveMember() {
        StudyGroupMember membership = mock(StudyGroupMember.class);
        when(membership.getStatus()).thenReturn(StudyGroupMemberStatus.PENDING);
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(membership));

        assertThatThrownBy(() -> documentService.createTicket(1L, 10L, 20L))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(StudyGroupErrorCode.FORBIDDEN);
    }

    @Test
    void storesCollaborativeStateAndMarkdownSnapshotForInternalServer() {
        StudyGroupDocument document = mock(StudyGroupDocument.class);
        when(documentRepository.findById(20L)).thenReturn(Optional.of(document));
        byte[] state = { 1, 2, 3 };

        documentService.updateState(
                "internal-secret",
                20L,
                Base64.getEncoder().encodeToString(state),
                "# 변경된 문서");

        verify(document).updateYjsState(argThat(actual -> java.util.Arrays.equals(actual, state)));
        verify(document).updateContent("# 변경된 문서");
    }
}
