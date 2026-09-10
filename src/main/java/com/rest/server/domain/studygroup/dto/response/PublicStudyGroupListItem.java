package com.rest.server.domain.studygroup.dto.response;

import com.rest.server.domain.studygroup.entity.StudyGroup;

public record PublicStudyGroupListItem(
        Long studyGroupId,
        String studyGroupName,
        long memberCount) {

    public static PublicStudyGroupListItem from(StudyGroup studyGroup, long memberCount) {
        return new PublicStudyGroupListItem(
                studyGroup.getId(),
                studyGroup.getName(),
                memberCount);
    }
}
