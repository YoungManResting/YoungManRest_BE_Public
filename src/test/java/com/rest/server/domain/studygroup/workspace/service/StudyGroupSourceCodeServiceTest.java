package com.rest.server.domain.studygroup.workspace.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.studygroup.workspace.dto.response.StudyGroupSourceCodeItem;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCode;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeMemo;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeMemoRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupSourceCodeCommentRepository;
import com.rest.server.domain.studygroup.workspace.entity.StudyGroupWorkspaceFolder;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupWorkspaceFolderRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class StudyGroupSourceCodeServiceTest {

    @Mock
    private StudyGroupSourceCodeRepository sourceCodeRepository;

    @Mock
    private StudyGroupSourceCodeMemoRepository sourceCodeMemoRepository;

    @Mock
    private StudyGroupSourceCodeCommentRepository sourceCodeCommentRepository;

    @Mock
    private StudyGroupWorkspaceFolderRepository folderRepository;

    @Mock
    private StudyGroupMemberRepository studyGroupMemberRepository;

    @Mock
    private StudyGroupWorkspaceAccessService workspaceAccessService;

    @Mock
    private StudyGroupCollaborationInternalAccessService collaborationInternalAccessService;

    @Mock
    private StudyGroupCollaborationTokenService collaborationTokenService;

    @InjectMocks
    private StudyGroupSourceCodeService sourceCodeService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(sourceCodeService, "webSocketUrl", "wss://collab.example.com");
    }

    @Test
    void givesOwnerWriteTicket() {
        mockActiveMember(1L);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        mockSourceCode(sourceCode);
        when(collaborationTokenService.createToken(1L, 10L, "source", 20L, "write"))
                .thenReturn("write-ticket");

        var ticket = sourceCodeService.createTicket(1L, 10L, 20L);

        assertThat(ticket.documentName()).isEqualTo("source-20");
        assertThat(ticket.token()).isEqualTo("write-ticket");
    }

    @Test
    void givesOtherActiveMemberReadTicket() {
        mockActiveMember(2L);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        mockSourceCode(sourceCode);
        when(collaborationTokenService.createToken(2L, 10L, "source", 20L, "read"))
                .thenReturn("read-ticket");

        var ticket = sourceCodeService.createTicket(2L, 10L, 20L);

        assertThat(ticket.token()).isEqualTo("read-ticket");
    }

    @Test
    void rejectsLanguageChangeByNonOwner() {
        mockActiveMember(2L);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        mockSourceCode(sourceCode);

        assertThatThrownBy(() -> sourceCodeService.updateLanguage(2L, 10L, 20L, "PYTHON"))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(StudyGroupErrorCode.FORBIDDEN);
    }

    @Test
    void changesOnlyLanguageForOwner() {
        mockActiveMember(1L);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        mockSourceCode(sourceCode);

        sourceCodeService.updateLanguage(1L, 10L, 20L, "PYTHON");

        verify(sourceCode).updateLanguage("PYTHON");
    }

    @Test
    void returnsSourceCodeMetadataWithoutLoadingContents() {
        mockActiveMember(1L);
        var item = new StudyGroupSourceCodeItem(
                20L, 1L, "사용자", "problem:1", "문제", "JAVA", false);
        when(sourceCodeRepository.findStudyGroupSourceCodeSummaries(10L)).thenReturn(List.of(item));

        var response = sourceCodeService.getSourceCodes(1L, 10L);

        assertThat(response.sourceCodes()).containsExactly(item);
    }

    @Test
    void reconcileUpdatesProblemTitle() {
        StudyGroupWorkspaceFolder rootFolder = mock(StudyGroupWorkspaceFolder.class);
        StudyGroupMember member = mock(StudyGroupMember.class);
        User user = mock(User.class);
        StudyGroupSourceCode existing = mock(StudyGroupSourceCode.class);
        when(folderRepository.findFirstByStudyGroupIdAndParentIsNullAndDeletedAtIsNullOrderById(10L))
                .thenReturn(Optional.of(rootFolder));
        when(studyGroupMemberRepository.findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByJoinedAtAsc(
                10L, StudyGroupMemberStatus.ACTIVE)).thenReturn(List.of(member));
        when(member.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(1L);
        when(existing.getOwner()).thenReturn(user);
        when(existing.getProblemKey()).thenReturn("problem:1");
        when(existing.getProblemTitle()).thenReturn("이전 제목");
        when(sourceCodeRepository.findAllByStudyGroupIdIncludingDeleted(10L)).thenReturn(List.of(existing));

        boolean changed = sourceCodeService.reconcileSchedule(
                10L,
                List.of(new StudyGroupScheduleProblem("problem:1", "새 제목")));

        verify(existing).updateProblemTitle("새 제목");
        assertThat(changed).isTrue();
    }

    @Test
    void reconcileSoftDeletesRemovedSourceCodeWithMemoAndComments() {
        StudyGroupWorkspaceFolder rootFolder = mock(StudyGroupWorkspaceFolder.class);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        StudyGroupSourceCodeMemo memo = mock(StudyGroupSourceCodeMemo.class);
        var comment = mock(com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeComment.class);
        when(sourceCode.getId()).thenReturn(20L);
        when(sourceCode.getProblemKey()).thenReturn("problem:1");
        when(folderRepository.findFirstByStudyGroupIdAndParentIsNullAndDeletedAtIsNullOrderById(10L))
                .thenReturn(Optional.of(rootFolder));
        when(studyGroupMemberRepository.findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByJoinedAtAsc(
                10L, StudyGroupMemberStatus.ACTIVE)).thenReturn(List.of());
        when(sourceCodeRepository.findAllByStudyGroupIdIncludingDeleted(10L)).thenReturn(List.of(sourceCode));
        when(sourceCodeMemoRepository.findBySourceCodeIdAndDeletedAtIsNull(20L)).thenReturn(Optional.of(memo));
        when(sourceCodeCommentRepository.findBySourceCodeId(20L)).thenReturn(List.of(comment));

        boolean changed = sourceCodeService.reconcileSchedule(10L, List.of());

        verify(sourceCode).delete();
        verify(memo).delete();
        verify(comment).delete();
        assertThat(changed).isTrue();
    }

    @Test
    void reconcileRestoresAReaddedSourceCodeWithMemoAndComments() {
        StudyGroupWorkspaceFolder rootFolder = mock(StudyGroupWorkspaceFolder.class);
        StudyGroupMember member = mock(StudyGroupMember.class);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        User owner = sourceCode.getOwner();
        StudyGroupSourceCodeMemo memo = mock(StudyGroupSourceCodeMemo.class);
        var comment = mock(com.rest.server.domain.studygroup.workspace.entity.StudyGroupSourceCodeComment.class);
        when(sourceCode.getId()).thenReturn(20L);
        when(sourceCode.getProblemKey()).thenReturn("problem:1");
        when(sourceCode.getProblemTitle()).thenReturn("문제");
        when(sourceCode.isDeleted()).thenReturn(true);
        when(folderRepository.findFirstByStudyGroupIdAndParentIsNullAndDeletedAtIsNullOrderById(10L))
                .thenReturn(Optional.of(rootFolder));
        when(studyGroupMemberRepository.findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByJoinedAtAsc(
                10L, StudyGroupMemberStatus.ACTIVE)).thenReturn(List.of(member));
        when(member.getUser()).thenReturn(owner);
        when(sourceCodeRepository.findAllByStudyGroupIdIncludingDeleted(10L)).thenReturn(List.of(sourceCode));
        when(sourceCodeMemoRepository.findBySourceCodeId(20L)).thenReturn(Optional.of(memo));
        when(memo.isDeleted()).thenReturn(true);
        when(sourceCodeCommentRepository.findBySourceCodeId(20L)).thenReturn(List.of(comment));
        when(comment.isDeleted()).thenReturn(true);

        boolean changed = sourceCodeService.reconcileSchedule(
                10L, List.of(new StudyGroupScheduleProblem("problem:1", "문제")));

        verify(sourceCode).restore();
        verify(memo).restore();
        verify(comment).restore();
        assertThat(changed).isTrue();
    }

    @Test
    void returnsAnEmptyMemoBeforeTheOwnerWritesOne() {
        mockActiveMember(1L);
        StudyGroupSourceCode sourceCode = mock(StudyGroupSourceCode.class);
        mockSourceCode(sourceCode);
        when(sourceCodeMemoRepository.findBySourceCodeIdAndDeletedAtIsNull(20L))
                .thenReturn(Optional.empty());

        var memo = sourceCodeService.getMemo(1L, 10L, 20L);

        assertThat(memo.completed()).isFalse();
        assertThat(memo.approach()).isEmpty();
    }

    @Test
    void rejectsMemoUpdateByNonOwner() {
        mockActiveMember(2L);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        mockSourceCode(sourceCode);

        var request = new com.rest.server.domain.studygroup.workspace.dto.request.SourceCodeMemoUpdateRequest(
                "O(n)", "O(1)", "접근", "아이디어");

        assertThatThrownBy(() -> sourceCodeService.updateMemo(2L, 10L, 20L, request))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(StudyGroupErrorCode.FORBIDDEN);
    }

    @Test
    void updatesOnlyCompletionForOwner() {
        mockActiveMember(1L);
        StudyGroupSourceCode sourceCode = sourceCodeOwnedBy(1L);
        StudyGroupSourceCodeMemo memo = mock(StudyGroupSourceCodeMemo.class);
        mockSourceCode(sourceCode);
        when(sourceCodeMemoRepository.findBySourceCodeIdAndDeletedAtIsNull(20L))
                .thenReturn(Optional.of(memo));

        sourceCodeService.updateCompletion(1L, 10L, 20L, true);

        verify(memo).updateCompleted(true);
    }

    private void mockActiveMember(Long userId) {
        org.mockito.Mockito.doNothing().when(workspaceAccessService).assertActiveMember(userId, 10L);
    }

    private void mockSourceCode(StudyGroupSourceCode sourceCode) {
        when(workspaceAccessService.getSourceCode(10L, 20L)).thenReturn(sourceCode);
    }

    private StudyGroupSourceCode sourceCodeOwnedBy(Long userId) {
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(userId);
        StudyGroupSourceCode sourceCode = mock(StudyGroupSourceCode.class);
        when(sourceCode.getOwner()).thenReturn(owner);
        return sourceCode;
    }
}
