package com.rest.server.domain.studygroup.dto.response;

import com.rest.server.domain.studygroup.entity.StudyGroup;

public record StudyGroupListItem(Long studyGroupId, String studyGroupName) {

    public static StudyGroupListItem from(StudyGroup studyGroup) {
        return new StudyGroupListItem(studyGroup.getId(), studyGroup.getName());
    }
}
