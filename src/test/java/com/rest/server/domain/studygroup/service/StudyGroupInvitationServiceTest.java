package com.rest.server.domain.studygroup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.StudyGroupInvitation;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupInvitationStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.repository.StudyGroupInvitationRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupJoinRequestRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class StudyGroupInvitationServiceTest {

    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private StudyGroupMemberRepository memberRepository;
    @Mock private StudyGroupInvitationRepository invitationRepository;
    @Mock private StudyGroupJoinRequestRepository joinRequestRepository;
    @Mock private UserRepository userRepository;
    @Mock private StudyGroupMembershipService membershipService;
    @InjectMocks private StudyGroupInvitationService service;

    @Test
    void managerSendsInvitationAsSeparateInvitationEntity() {
        User managerUser = user(1L, "manager");
        User invitedUser = user(2L, "invited");
        StudyGroup studyGroup = group(10L);
        StudyGroupMember manager = StudyGroupMember.create(
                managerUser, studyGroup, StudyGroupRole.OWNER, null, Instant.now());
        when(membershipService.requireManager(1L, 10L)).thenReturn(manager);
        when(studyGroupRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(studyGroup));
        when(userRepository.findByNicknameAndDeletedAtIsNull("invited")).thenReturn(List.of(invitedUser));
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());
        when(joinRequestRepository.findByStudyGroupIdAndApplicantIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());
        when(invitationRepository.findByStudyGroupIdAndInvitedUserIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());

        service.sendInvitation(1L, 10L, "invited");

        ArgumentCaptor<StudyGroupInvitation> captor = ArgumentCaptor.forClass(StudyGroupInvitation.class);
        verify(invitationRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StudyGroupInvitationStatus.PENDING);
        assertThat(captor.getValue().getInvitedUser()).isSameAs(invitedUser);
    }

    @Test
    void recipientAcceptsInvitationAndBecomesMember() {
        User recipient = user(2L, "recipient");
        StudyGroup studyGroup = group(10L);
        StudyGroupInvitation invitation = StudyGroupInvitation.create(studyGroup, recipient, user(1L, "manager"));
        when(invitationRepository.findByIdAndInvitedUserIdAndStatusAndDeletedAtIsNull(
                20L, 2L, StudyGroupInvitationStatus.PENDING)).thenReturn(Optional.of(invitation));

        service.acceptInvitation(2L, 20L);

        verify(membershipService).addMember(studyGroup, recipient);
        assertThat(invitation.getStatus()).isEqualTo(StudyGroupInvitationStatus.ACCEPTED);
    }

    private User user(Long id, String nickname) {
        User user = User.create(nickname);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private StudyGroup group(Long id) {
        StudyGroup group = StudyGroup.create("스터디", "소개");
        ReflectionTestUtils.setField(group, "id", id);
        return group;
    }
}
