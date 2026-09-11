package com.rest.server.domain.studygroup.dto.response;

import com.rest.server.domain.studygroup.entity.StudyGroup;

public record PublicStudyGroupListItem(
        Long studyGroupId,
        String studyGroupName,
        long memberCount,
        long capacity,
        String description) {

    public static PublicStudyGroupListItem from(StudyGroup studyGroup, long memberCount) {
        return new PublicStudyGroupListItem(
                studyGroup.getId(),
                studyGroup.getName(),
                memberCount,
                StudyGroup.MAX_MEMBER_COUNT,
                studyGroup.getDescription());
    }
}
