package com.rest.server.domain.studygroup.dto.response;

import com.rest.server.domain.studygroup.entity.StudyGroup;

public record StudyGroupListItem(Long studyGroupId, String studyGroupName, long memberCount) {

    public static StudyGroupListItem from(StudyGroup studyGroup, long memberCount) {
        return new StudyGroupListItem(studyGroup.getId(), studyGroup.getName(), memberCount);
    }
}
