package com.rest.server.domain.studygroup.dto.response;

import java.util.List;

public record StudyGroupListResponse(
        List<StudyGroupListItem> studyGroups,
        Long nextCursor,
        boolean hasNext) {
}
