package com.rest.server.domain.studygroup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.exception.StudyGroupErrorCode;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.domain.studygroup.repository.StudyGroupRepository;
import com.rest.server.domain.studygroup.workspace.service.StudyGroupDocumentService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class StudyGroupMembershipServiceTest {

    @Mock private StudyGroupMemberRepository memberRepository;
    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private StudyGroupDocumentService documentService;
    @InjectMocks private StudyGroupMembershipService service;

    @Test
    void rejectsMembershipWhenStudyGroupAlreadyHasTenActiveMembers() {
        StudyGroup studyGroup = studyGroup(10L);
        User user = user(2L);
        when(studyGroupRepository.lockByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(studyGroup));
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 2L))
                .thenReturn(Optional.empty());
        when(memberRepository.countByStudyGroupIdAndDeletedAtIsNull(10L)).thenReturn(10L);

        RestApiException exception = org.assertj.core.api.Assertions.catchThrowableOfType(
                () -> service.addMember(studyGroup, user),
                RestApiException.class);

        assertThat(exception.getErrorCode()).isEqualTo(StudyGroupErrorCode.STUDY_GROUP_MEMBER_LIMIT_REACHED);
        verify(memberRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verify(documentService, never()).reconcileScheduleForStudyGroup(org.mockito.ArgumentMatchers.anyLong());
    }

    private StudyGroup studyGroup(Long id) {
        StudyGroup studyGroup = StudyGroup.create("스터디", "소개");
        ReflectionTestUtils.setField(studyGroup, "id", id);
        return studyGroup;
    }

    private User user(Long id) {
        User user = User.create("사용자");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
