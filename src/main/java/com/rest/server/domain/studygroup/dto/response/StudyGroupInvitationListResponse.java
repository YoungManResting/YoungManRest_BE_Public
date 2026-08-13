package com.rest.server.domain.studygroup.dto.response;

import java.util.List;

public record StudyGroupInvitationListResponse(List<StudyGroupInvitationListItem> invitations) {
}
