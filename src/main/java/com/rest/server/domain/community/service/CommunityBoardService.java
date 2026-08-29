package com.rest.server.domain.community.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.community.dto.response.CommunityBoardListResponse;
import com.rest.server.domain.community.dto.response.CommunityBoardResponse;
import com.rest.server.domain.community.repository.CommunityBoardRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommunityBoardService {

    private final CommunityBoardRepository communityBoardRepository;

    @Transactional(readOnly = true)
    public CommunityBoardListResponse getBoards() {
        List<CommunityBoardResponse> boards = communityBoardRepository
                .findByDeletedAtIsNullOrderByDisplayOrderAsc()
                .stream()
                .map(CommunityBoardResponse::from)
                .toList();
        return new CommunityBoardListResponse(boards);
    }
}
