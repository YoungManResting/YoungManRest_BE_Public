package com.rest.server.domain.studygroup.service;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class StudyGroupServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudyGroupRepository studyGroupRepository;

    @Mock
    private StudyGroupMemberRepository studyGroupMemberRepository;

    @InjectMocks
    private StudyGroupService studyGroupService;

    @Test
    void getsJoinedStudyGroupsWithCursorPagination() {
        StudyGroup first = mock(StudyGroup.class);
        StudyGroup second = mock(StudyGroup.class);
        StudyGroup extra = mock(StudyGroup.class);
        when(first.getId()).thenReturn(10L);
        when(first.getName()).thenReturn("첫 번째");
        when(second.getId()).thenReturn(9L);
        when(second.getName()).thenReturn("두 번째");
        when(studyGroupMemberRepository.countByStudyGroupIdAndStatusAndDeletedAtIsNull(
                10L, StudyGroupMemberStatus.ACTIVE)).thenReturn(5L);
        when(studyGroupMemberRepository.countByStudyGroupIdAndStatusAndDeletedAtIsNull(
                9L, StudyGroupMemberStatus.ACTIVE)).thenReturn(4L);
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
}
