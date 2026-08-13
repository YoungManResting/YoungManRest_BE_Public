package com.rest.server.domain.studygroup.dto.response;

import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupRole;

public record StudyGroupMemberListItem(Long userId, String nickname, StudyGroupRole role) {

    public static StudyGroupMemberListItem from(StudyGroupMember member) {
        return new StudyGroupMemberListItem(
                member.getUser().getId(),
                member.getUser().getNickname(),
                member.getRole());
    }
}
