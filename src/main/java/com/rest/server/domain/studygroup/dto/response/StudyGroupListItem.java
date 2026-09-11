package com.rest.server.domain.studygroup.dto.response;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;

public record StudyGroupListItem(
        Long studyGroupId,
        String studyGroupName,
        long memberCount,
        long capacity,
        String description,
        StudyGroupRole currentUserRole,
        boolean isPrivate) {

    public static StudyGroupListItem from(StudyGroup studyGroup, long memberCount, StudyGroupRole role) {
        return new StudyGroupListItem(
                studyGroup.getId(),
                studyGroup.getName(),
                memberCount,
                StudyGroup.MAX_MEMBER_COUNT,
                studyGroup.getDescription(),
                role,
                studyGroup.isPrivate());
    }
}
