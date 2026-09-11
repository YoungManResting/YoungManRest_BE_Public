package com.rest.server.domain.studygroup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.studygroup.dto.response.StudyGroupListResponse;
import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupInvitationRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupJoinRequestRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupDocumentRepository;
import com.rest.server.domain.studygroup.workspace.repository.StudyGroupWorkspaceFolderRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class StudyGroupServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private StudyGroupMemberRepository memberRepository;
    @Mock private StudyGroupInvitationRepository invitationRepository;
    @Mock private StudyGroupJoinRequestRepository joinRequestRepository;
    @Mock private StudyGroupWorkspaceFolderRepository folderRepository;
    @Mock private StudyGroupDocumentRepository documentRepository;
    @InjectMocks private StudyGroupService service;

    @Test
    void returnsMembershipRoleWithJoinedStudyGroups() {
        StudyGroup studyGroup = mock(StudyGroup.class);
        StudyGroupMember membership = mock(StudyGroupMember.class);
        when(studyGroup.getId()).thenReturn(10L);
        when(studyGroup.getName()).thenReturn("스터디");
        when(studyGroup.getDescription()).thenReturn("소개");
        when(memberRepository.countByStudyGroupIdAndDeletedAtIsNull(10L)).thenReturn(3L);
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(membership));
        when(membership.getRole()).thenReturn(StudyGroupRole.ADMIN);
        when(studyGroupRepository.findJoinedStudyGroups(any(), any(), any()))
                .thenReturn(List.of(studyGroup));

        StudyGroupListResponse response = service.getStudyGroups(1L, null, 10);

        assertThat(response.studyGroups().getFirst().currentUserRole()).isEqualTo(StudyGroupRole.ADMIN);
        assertThat(response.studyGroups().getFirst().memberCount()).isEqualTo(3L);
        assertThat(response.studyGroups().getFirst().capacity()).isEqualTo(10L);
        assertThat(response.studyGroups().getFirst().description()).isEqualTo("소개");
    }

    @Test
    void createsStudyGroupWithOwnerMembership() {
        User owner = user(1L, "owner");
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(studyGroupRepository.save(any(StudyGroup.class))).thenAnswer(invocation -> {
            StudyGroup studyGroup = invocation.getArgument(0);
            ReflectionTestUtils.setField(studyGroup, "id", 10L);
            return studyGroup;
        });
        when(folderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Long id = service.createStudyGroup(1L, "스터디", "소개", false);

        ArgumentCaptor<StudyGroupMember> captor = ArgumentCaptor.forClass(StudyGroupMember.class);
        verify(memberRepository).save(captor.capture());
        assertThat(id).isEqualTo(10L);
        assertThat(captor.getValue().getRole()).isEqualTo(StudyGroupRole.OWNER);
        assertThat(captor.getValue().getJoinedAt()).isNotNull();
    }

    @Test
    void adminCanUpdateStudyGroupName() {
        StudyGroup studyGroup = StudyGroup.create("기존 이름", "소개");
        StudyGroupMember admin = member(user(1L, "admin"), studyGroup, StudyGroupRole.ADMIN);
        when(studyGroupRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(studyGroup));
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(admin));

        service.updateStudyGroupName(1L, 10L, "새 이름");

        assertThat(studyGroup.getName()).isEqualTo("새 이름");
    }

    @Test
    void regularMemberCannotUpdateStudyGroup() {
        StudyGroup studyGroup = StudyGroup.create("스터디", "소개");
        StudyGroupMember member = member(user(1L, "member"), studyGroup, StudyGroupRole.MEMBER);
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(member));

        assertThatThrownBy(() -> service.updateStudyGroupName(1L, 10L, "새 이름"))
                .isInstanceOf(RestApiException.class);
    }

    @Test
    void ownerLeavingTransfersOwnershipToNextMember() {
        StudyGroup studyGroup = StudyGroup.create("스터디", "소개");
        StudyGroupMember owner = member(user(1L, "owner"), studyGroup, StudyGroupRole.OWNER);
        StudyGroupMember next = member(user(2L, "next"), studyGroup, StudyGroupRole.MEMBER);
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 1L))
                .thenReturn(Optional.of(owner));
        when(memberRepository.findFirstByStudyGroupIdAndUserIdNotAndDeletedAtIsNullOrderByJoinedAtAsc(10L, 1L))
                .thenReturn(Optional.of(next));

        service.leaveStudyGroup(1L, 10L);

        assertThat(owner.isDeleted()).isTrue();
        assertThat(next.getRole()).isEqualTo(StudyGroupRole.OWNER);
    }

    private User user(Long id, String nickname) {
        User user = User.create(nickname);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private StudyGroupMember member(User user, StudyGroup group, StudyGroupRole role) {
        return StudyGroupMember.create(user, group, role, null, Instant.now());
    }
}
