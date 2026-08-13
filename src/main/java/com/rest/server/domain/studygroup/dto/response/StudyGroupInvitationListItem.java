package com.rest.server.domain.studygroup.dto.response;

import java.time.Instant;

import com.rest.server.domain.studygroup.entity.StudyGroupMember;

public record StudyGroupInvitationListItem(
        Long invitationId,
        Long studyGroupId,
        String studyGroupName,
        String nickname,
        Instant createdAt) {

    public static StudyGroupInvitationListItem from(StudyGroupMember invitation) {
        return new StudyGroupInvitationListItem(
                invitation.getId(),
                invitation.getStudyGroup().getId(),
                invitation.getStudyGroup().getName(),
                invitation.getUser().getNickname(),
                invitation.getCreatedAt());
    }
}
