package com.rest.server.domain.studygroup.dto.response;

import java.time.Instant;

import com.rest.server.domain.studygroup.entity.StudyGroupInvitation;

public record StudyGroupInvitationListItem(
        Long invitationId,
        Long studyGroupId,
        String studyGroupName,
        String invitedUserNickname,
        Instant sentAt) {

    public static StudyGroupInvitationListItem from(StudyGroupInvitation invitation) {
        return new StudyGroupInvitationListItem(
                invitation.getId(),
                invitation.getStudyGroup().getId(),
                invitation.getStudyGroup().getName(),
                invitation.getInvitedUser().getNickname(),
                invitation.getSentAt());
    }
}
