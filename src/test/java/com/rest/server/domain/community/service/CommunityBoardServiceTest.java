package com.rest.server.domain.community.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.rest.server.domain.community.entity.CommunityBoard;
import com.rest.server.domain.community.repository.CommunityBoardRepository;

class CommunityBoardServiceTest {

    @Test
    void returnsActiveBoardsInDisplayOrder() {
        CommunityBoardRepository repository = mock(CommunityBoardRepository.class);
        CommunityBoard itBoard = mock(CommunityBoard.class);
        CommunityBoard feedbackBoard = mock(CommunityBoard.class);
        when(itBoard.getId()).thenReturn(1L);
        when(itBoard.getSlug()).thenReturn("it");
        when(itBoard.getName()).thenReturn("IT 이슈");
        when(feedbackBoard.getId()).thenReturn(3L);
        when(feedbackBoard.getSlug()).thenReturn("feedback");
        when(feedbackBoard.getName()).thenReturn("피드백");
        when(repository.findByDeletedAtIsNullOrderByDisplayOrderAsc())
                .thenReturn(List.of(itBoard, feedbackBoard));

        var response = new CommunityBoardService(repository).getBoards();

        assertThat(response.boards())
                .extracting(board -> board.slug(), board -> board.name())
                .containsExactly(tuple("it", "IT 이슈"), tuple("feedback", "피드백"));
    }

}
