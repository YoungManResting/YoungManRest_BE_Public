package com.rest.server.domain.studygroup.dto.response;

import java.time.Instant;

import com.rest.server.domain.studygroup.entity.StudyGroupJoinRequest;

public record StudyGroupJoinRequestListItem(
        Long joinRequestId,
        Long studyGroupId,
        String studyGroupName,
        String applicantNickname,
        Instant requestedAt) {

    public static StudyGroupJoinRequestListItem from(StudyGroupJoinRequest joinRequest) {
        return new StudyGroupJoinRequestListItem(
                joinRequest.getId(),
                joinRequest.getStudyGroup().getId(),
                joinRequest.getStudyGroup().getName(),
                joinRequest.getApplicant().getNickname(),
                joinRequest.getRequestedAt());
    }
}
