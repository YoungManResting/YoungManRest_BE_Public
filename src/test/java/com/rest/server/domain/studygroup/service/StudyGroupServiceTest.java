package com.rest.server.domain.studygroup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.dto.response.StudyGroupListResponse;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupDocumentRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupWorkspaceFolderRepository;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupDocumentService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class StudyGroupServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudyGroupRepository studyGroupRepository;

    @Mock
    private StudyGroupMemberRepository studyGroupMemberRepository;

    @Mock
    private StudyGroupWorkspaceFolderRepository folderRepository;

    @Mock
    private StudyGroupDocumentRepository documentRepository;

    @Mock
    private StudyGroupDocumentService documentService;

    @InjectMocks
    private StudyGroupService studyGroupService;

    @Test
    void getsJoinedStudyGroupsWithCursorPagination() {
        StudyGroup first = mock(StudyGroup.class);
        StudyGroup second = mock(StudyGroup.class);
        StudyGroup extra = mock(StudyGroup.class);
        StudyGroupMember firstMembership = mock(StudyGroupMember.class);
        StudyGroupMember secondMembership = mock(StudyGroupMember.class);
        when(first.getId()).thenReturn(10L);
        when(first.getName()).thenReturn("첫 번째");
        when(second.getId()).thenReturn(9L);
        when(second.getName()).thenReturn("두 번째");
        when(studyGroupMemberRepository.countByStudyGroupIdAndStatusAndDeletedAtIsNull(
                10L, StudyGroupMemberStatus.ACTIVE)).thenReturn(5L);
        when(studyGroupMemberRepository.countByStudyGroupIdAndStatusAndDeletedAtIsNull(
                9L, StudyGroupMemberStatus.ACTIVE)).thenReturn(4L);
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(firstMembership));
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(9L, 1L))
                .thenReturn(Optional.of(secondMembership));
        when(firstMembership.getRole()).thenReturn(StudyGroupRole.OWNER);
        when(secondMembership.getRole()).thenReturn(StudyGroupRole.MEMBER);
        when(studyGroupRepository.findJoinedStudyGroups(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.eq(StudyGroupMemberStatus.ACTIVE),
                org.mockito.ArgumentMatchers.isNull(),
                any()))
                .thenReturn(List.of(first, second, extra));

        StudyGroupListResponse response = studyGroupService.getStudyGroups(1L, null, 2);

        assertThat(response.studyGroups()).hasSize(2);
        assertThat(response.studyGroups().getFirst().studyGroupId()).isEqualTo(10L);
        assertThat(response.studyGroups().getFirst().memberCount()).isEqualTo(5L);
        assertThat(response.studyGroups().getFirst().isOwner()).isTrue();
        assertThat(response.nextCursor()).isEqualTo(9L);
        assertThat(response.hasNext()).isTrue();
    }

    @Test
    void createsStudyGroupWithRequesterAsActiveOwner() {
        User owner = User.create("owner");
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(studyGroupRepository.save(any(StudyGroup.class)))
                .thenAnswer(invocation -> {
                    StudyGroup studyGroup = invocation.getArgument(0);
                    org.springframework.test.util.ReflectionTestUtils.setField(studyGroup, "id", 10L);
                    return studyGroup;
                });
        when(folderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Long studyGroupId = studyGroupService.createStudyGroup(1L, "스터디 이름", "스터디 소개");

        ArgumentCaptor<StudyGroupMember> memberCaptor = ArgumentCaptor.forClass(StudyGroupMember.class);
        verify(studyGroupMemberRepository).save(memberCaptor.capture());
        StudyGroupMember member = memberCaptor.getValue();

        assertThat(member.getUser()).isSameAs(owner);
        assertThat(studyGroupId).isEqualTo(10L);
        assertThat(member.getStudyGroup().getName()).isEqualTo("스터디 이름");
        assertThat(member.getStudyGroup().getDescription()).isEqualTo("스터디 소개");
        assertThat(member.getRole()).isEqualTo(StudyGroupRole.OWNER);
        assertThat(member.getStatus()).isEqualTo(StudyGroupMemberStatus.ACTIVE);
        assertThat(member.getJoinedAt()).isNotNull();
        verify(documentRepository, org.mockito.Mockito.times(2)).save(any());
    }

    @Test
    void activeOwnerCanInviteUserByNickname() {
        User owner = User.create("owner");
        User invitedUser = User.create("invited");
        StudyGroup studyGroup = StudyGroup.create("study", "소개");
        StudyGroupMember ownerMembership = StudyGroupMember.create(
                owner,
                studyGroup,
                StudyGroupRole.OWNER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        org.springframework.test.util.ReflectionTestUtils.setField(invitedUser, "id", 2L);

        when(studyGroupRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(studyGroup));
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(ownerMembership));
        when(userRepository.findByNicknameAndDeletedAtIsNull("invited"))
                .thenReturn(List.of(invitedUser));
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());

        studyGroupService.inviteMember(1L, 10L, "invited");

        ArgumentCaptor<StudyGroupMember> memberCaptor = ArgumentCaptor.forClass(StudyGroupMember.class);
        verify(studyGroupMemberRepository).save(memberCaptor.capture());
        assertThat(memberCaptor.getValue().getUser()).isSameAs(invitedUser);
        assertThat(memberCaptor.getValue().getRole()).isEqualTo(StudyGroupRole.MEMBER);
        assertThat(memberCaptor.getValue().getStatus()).isEqualTo(StudyGroupMemberStatus.PENDING);
    }

    @Test
    void acceptsPendingInvitationForRecipient() {
        User user = User.create("member");
        StudyGroupMember invitation = StudyGroupMember.create(
                user,
                StudyGroup.create("study", "소개"),
                StudyGroupRole.MEMBER,
                StudyGroupMemberStatus.PENDING,
                null,
                null,
                null);
        when(studyGroupMemberRepository.findByIdAndUserIdAndStatusAndDeletedAtIsNull(
                20L, 1L, StudyGroupMemberStatus.PENDING)).thenReturn(Optional.of(invitation));

        studyGroupService.acceptInvitation(1L, 20L);

        assertThat(invitation.getStatus()).isEqualTo(StudyGroupMemberStatus.ACTIVE);
        assertThat(invitation.getJoinedAt()).isNotNull();
        verify(documentService).reconcileScheduleForStudyGroup(invitation.getStudyGroup().getId());
    }

    @Test
    void rejectsPendingInvitationForRecipient() {
        User user = User.create("member");
        StudyGroupMember invitation = StudyGroupMember.create(
                user,
                StudyGroup.create("study", "소개"),
                StudyGroupRole.MEMBER,
                StudyGroupMemberStatus.PENDING,
                null,
                null,
                null);
        when(studyGroupMemberRepository.findByIdAndUserIdAndStatusAndDeletedAtIsNull(
                20L, 1L, StudyGroupMemberStatus.PENDING)).thenReturn(Optional.of(invitation));

        studyGroupService.rejectInvitation(1L, 20L);

        assertThat(invitation.getStatus()).isEqualTo(StudyGroupMemberStatus.REJECTED);
    }

    @Test
    void activeAdminCanUpdateStudyGroupName() {
        User admin = User.create("admin");
        StudyGroup studyGroup = StudyGroup.create("기존 이름", "기존 소개");
        StudyGroupMember membership = StudyGroupMember.create(
                admin,
                studyGroup,
                StudyGroupRole.ADMIN,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        when(studyGroupRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(studyGroup));
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(membership));

        studyGroupService.updateStudyGroupName(1L, 10L, "변경된 이름");

        assertThat(studyGroup.getName()).isEqualTo("변경된 이름");
    }

    @Test
    void ownerCanSoftDeleteStudyGroupAndMemberships() {
        User owner = User.create("owner");
        StudyGroup studyGroup = StudyGroup.create("study", "소개");
        StudyGroupMember membership = StudyGroupMember.create(
                owner,
                studyGroup,
                StudyGroupRole.OWNER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        when(studyGroupRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(studyGroup));
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(membership));

        studyGroupService.deleteStudyGroup(1L, 10L);

        assertThat(studyGroup.isDeleted()).isTrue();
        assertThat(membership.isDeleted()).isTrue();
    }

    @Test
    void ownerLeavingStudyTransfersOwnershipToTheNextJoinedMember() {
        User owner = User.create("owner");
        User nextMember = User.create("next");
        StudyGroup studyGroup = StudyGroup.create("study", "소개");
        StudyGroupMember ownerMembership = StudyGroupMember.create(
                owner,
                studyGroup,
                StudyGroupRole.OWNER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        StudyGroupMember nextMembership = StudyGroupMember.create(
                nextMember,
                studyGroup,
                StudyGroupRole.MEMBER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(ownerMembership));
        when(studyGroupMemberRepository
                .findFirstByStudyGroupIdAndStatusAndUserIdNotAndDeletedAtIsNullOrderByJoinedAtAsc(
                        10L,
                        StudyGroupMemberStatus.ACTIVE,
                        1L))
                .thenReturn(Optional.of(nextMembership));

        studyGroupService.leaveStudyGroup(1L, 10L);

        assertThat(ownerMembership.isDeleted()).isTrue();
        assertThat(nextMembership.getRole()).isEqualTo(StudyGroupRole.OWNER);
    }

    @Test
    void loneOwnerCannotLeaveStudyGroup() {
        User owner = User.create("owner");
        StudyGroupMember ownerMembership = StudyGroupMember.create(
                owner,
                StudyGroup.create("study", "소개"),
                StudyGroupRole.OWNER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(ownerMembership));
        when(studyGroupMemberRepository
                .findFirstByStudyGroupIdAndStatusAndUserIdNotAndDeletedAtIsNullOrderByJoinedAtAsc(
                        10L,
                        StudyGroupMemberStatus.ACTIVE,
                        1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> studyGroupService.leaveStudyGroup(1L, 10L))
                .isInstanceOf(RestApiException.class);
        assertThat(ownerMembership.isDeleted()).isFalse();
    }

    @Test
    void ownerCanTransferStudyGroupOwnershipToAnActiveMember() {
        User owner = User.create("owner");
        User member = User.create("member");
        StudyGroup studyGroup = StudyGroup.create("study", "소개");
        StudyGroupMember ownerMembership = StudyGroupMember.create(
                owner,
                studyGroup,
                StudyGroupRole.OWNER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        StudyGroupMember memberMembership = StudyGroupMember.create(
                member,
                studyGroup,
                StudyGroupRole.MEMBER,
                StudyGroupMemberStatus.ACTIVE,
                null,
                null,
                Instant.now());
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(ownerMembership));
        when(studyGroupMemberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.of(memberMembership));

        studyGroupService.transferStudyGroupOwnership(1L, 10L, 2L);

        assertThat(ownerMembership.getRole()).isEqualTo(StudyGroupRole.MEMBER);
        assertThat(memberMembership.getRole()).isEqualTo(StudyGroupRole.OWNER);
    }
}
