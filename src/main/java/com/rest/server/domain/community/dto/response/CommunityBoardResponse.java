package com.rest.server.domain.community.dto.response;

import com.rest.server.domain.community.entity.CommunityBoard;

public record CommunityBoardResponse(Long id, String slug, String name) {

    public static CommunityBoardResponse from(CommunityBoard board) {
        return new CommunityBoardResponse(board.getId(), board.getSlug(), board.getName());
    }
}
