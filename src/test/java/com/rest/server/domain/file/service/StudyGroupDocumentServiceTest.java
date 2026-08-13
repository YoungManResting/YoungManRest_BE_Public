package com.rest.server.domain.file.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.file.entity.Document;
import com.rest.server.domain.file.repository.DocumentRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class StudyGroupDocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private StudyGroupMemberRepository studyGroupMemberRepository;

    @InjectMocks
    private StudyGroupDocumentService documentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(documentService, "webSocketUrl", "wss://collab.example.com");
        ReflectionTestUtils.setField(documentService, "tokenSecret", "token-secret");
        ReflectionTestUtils.setField(documentService, "internalSecret", "internal-secret");
    }

    @Test
    void createsShortLivedTicketForActiveMemberAndRequestedDocument() {
        StudyGroupMember membership = mock(StudyGroupMember.class);
        Document document = mock(Document.class);
        when(membership.getStatus()).thenReturn(StudyGroupMemberStatus.ACTIVE);
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(membership));
        when(documentRepository.findStudyGroupDocument(10L, 20L)).thenReturn(Optional.of(document));

        var ticket = documentService.createTicket(1L, 10L, 20L);

        assertThat(ticket.webSocketUrl()).isEqualTo("wss://collab.example.com");
        assertThat(ticket.documentName()).isEqualTo("document-20");
        String encodedPayload = ticket.token().substring(0, ticket.token().indexOf('.'));
        String payload = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
        assertThat(payload).startsWith("1:10:20:");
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
        Document document = mock(Document.class);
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
