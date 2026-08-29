package com.rest.server.domain.community.dto.response;

import java.util.List;

public record CommunityCommentListResponse(List<CommunityCommentResponse> comments) {
}
