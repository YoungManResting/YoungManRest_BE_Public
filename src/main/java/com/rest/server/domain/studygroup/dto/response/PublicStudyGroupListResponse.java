package com.rest.server.domain.studygroup.dto.response;

import java.util.List;

public record PublicStudyGroupListResponse(
        List<PublicStudyGroupListItem> studyGroups,
        Long nextCursor,
        boolean hasNext) {
}
