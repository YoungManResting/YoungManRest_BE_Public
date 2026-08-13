package com.rest.server.domain.scheduleagent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.scheduleagent.dto.request.ScheduleAgentMessageRequest;
import com.rest.server.domain.scheduleagent.dto.request.ScheduleAgentMessageRequest.CurrentWeekSnapshot;
import com.rest.server.domain.scheduleagent.dto.request.ScheduleAgentMessageRequest.ScheduleRow;
import com.rest.server.domain.scheduleagent.entity.ScheduleAgentChatRole;
import com.rest.server.domain.scheduleagent.exception.ScheduleAgentErrorCode;
import com.rest.server.domain.scheduleagent.service.ScheduleAgentChatPersistenceService.StoredMessage;
import com.rest.server.domain.scheduleagent.service.UpstageScheduleAgentClient.ChatMessage;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class ScheduleAgentServiceTest {

    @Mock
    private ScheduleAgentChatPersistenceService persistenceService;

    @Mock
    private UpstageScheduleAgentClient upstageClient;

    private ScheduleAgentService scheduleAgentService;

    @BeforeEach
    void setUp() {
        scheduleAgentService = new ScheduleAgentService(
                persistenceService,
                upstageClient,
                new ObjectMapper().findAndRegisterModules());
    }

    @Test
    void sendsCurrentWeekAndSessionHistoryInEnglishSystemPromptAndStoresAnswer() {
        UUID sessionId = UUID.randomUUID();
        ScheduleAgentMessageRequest request = request(
                sessionId,
                LocalDate.of(2026, 8, 10),
                LocalDate.of(2026, 8, 16));
        when(persistenceService.startTurn(sessionId, 10L, 1L, "이번 주 문제 알려줘"))
                .thenReturn(List.of(
                        new StoredMessage(ScheduleAgentChatRole.USER, "전에 뭐가 있었지?"),
                        new StoredMessage(ScheduleAgentChatRole.ASSISTANT, "이분 탐색 문제가 있습니다.")));
        when(upstageClient.complete(anyList())).thenReturn("이번 주에는 수 찾기 문제가 있습니다.");

        var response = scheduleAgentService.chat(1L, 10L, request);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ChatMessage>> messagesCaptor = ArgumentCaptor.forClass(List.class);
        verify(upstageClient).complete(messagesCaptor.capture());
        List<ChatMessage> messages = messagesCaptor.getValue();
        assertThat(messages).hasSize(4);
        assertThat(messages.getFirst().role()).isEqualTo("system");
        assertThat(messages.getFirst().content())
                .contains("Always answer the user in Korean")
                .contains("2026-08-10")
                .contains("수 찾기")
                .doesNotContain("tool");
        assertThat(messages.get(1).content()).isEqualTo("전에 뭐가 있었지?");
        assertThat(messages.getLast().content()).isEqualTo("이번 주 문제 알려줘");
        assertThat(response.message()).isEqualTo("이번 주에는 수 찾기 문제가 있습니다.");
        verify(persistenceService).saveAssistant(
                sessionId,
                10L,
                1L,
                "이번 주에는 수 찾기 문제가 있습니다.");
    }

    @Test
    void rejectsSnapshotThatIsNotMondayThroughSunday() {
        ScheduleAgentMessageRequest request = request(
                UUID.randomUUID(),
                LocalDate.of(2026, 8, 11),
                LocalDate.of(2026, 8, 17));

        assertThatThrownBy(() -> scheduleAgentService.chat(1L, 10L, request))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(ScheduleAgentErrorCode.INVALID_WEEK);
    }

    private ScheduleAgentMessageRequest request(UUID sessionId, LocalDate start, LocalDate end) {
        return new ScheduleAgentMessageRequest(
                sessionId,
                "이번 주 문제 알려줘",
                new CurrentWeekSnapshot(
                        start,
                        end,
                        List.of(new ScheduleRow(
                                "2026-08-11",
                                "이분 탐색",
                                "수 찾기",
                                "https://www.acmicpc.net/problem/1920"))));
    }
}
