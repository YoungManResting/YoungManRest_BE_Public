package com.rest.server.domain.studygroup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.StudyGroupJoinRequest;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupJoinRequestStatus;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;
import com.rest.server.domain.studygroup.repository.StudyGroupInvitationRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupJoinRequestRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class StudyGroupJoinRequestServiceTest {

    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private StudyGroupMemberRepository memberRepository;
    @Mock private StudyGroupJoinRequestRepository joinRequestRepository;
    @Mock private StudyGroupInvitationRepository invitationRepository;
    @Mock private UserRepository userRepository;
    @Mock private StudyGroupMembershipService membershipService;
    @InjectMocks private StudyGroupJoinRequestService service;

    @Test
    void userSubmitsJoinRequestWithoutCreatingMembership() {
        User applicant = user(2L, "applicant");
        StudyGroup studyGroup = group(10L);
        when(studyGroupRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(studyGroup));
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());
        when(invitationRepository.findByStudyGroupIdAndInvitedUserIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());
        when(joinRequestRepository.findByStudyGroupIdAndApplicantIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());
        when(userRepository.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(applicant));
        when(joinRequestRepository.save(any(StudyGroupJoinRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.submitJoinRequest(2L, 10L);

        ArgumentCaptor<StudyGroupJoinRequest> captor = ArgumentCaptor.forClass(StudyGroupJoinRequest.class);
        verify(joinRequestRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StudyGroupJoinRequestStatus.PENDING);
    }

    @Test
    void managerApprovesJoinRequestAndCreatesMembership() {
        User managerUser = user(1L, "manager");
        User applicant = user(2L, "applicant");
        StudyGroup studyGroup = group(10L);
        StudyGroupJoinRequest joinRequest = StudyGroupJoinRequest.create(studyGroup, applicant);
        StudyGroupMember manager = StudyGroupMember.create(
                managerUser, studyGroup, StudyGroupRole.OWNER, null, Instant.now());
        when(joinRequestRepository.findByIdAndStatusAndDeletedAtIsNull(
                20L, StudyGroupJoinRequestStatus.PENDING)).thenReturn(Optional.of(joinRequest));
        when(membershipService.requireManager(1L, 10L)).thenReturn(manager);

        service.approveJoinRequest(1L, 20L);

        verify(membershipService).addMember(studyGroup, applicant);
        assertThat(joinRequest.getStatus()).isEqualTo(StudyGroupJoinRequestStatus.APPROVED);
        assertThat(joinRequest.getReviewedByUser()).isSameAs(managerUser);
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
