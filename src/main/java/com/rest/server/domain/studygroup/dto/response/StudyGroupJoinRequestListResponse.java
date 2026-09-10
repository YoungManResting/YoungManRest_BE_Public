package com.rest.server.domain.studygroup.dto.response;

import java.util.List;

public record StudyGroupJoinRequestListResponse(List<StudyGroupJoinRequestListItem> joinRequests) {
}
