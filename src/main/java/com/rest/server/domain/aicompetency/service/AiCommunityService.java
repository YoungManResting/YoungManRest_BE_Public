package com.rest.server.domain.aicompetency.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.rest.server.domain.aicompetency.dto.request.*;
import com.rest.server.domain.aicompetency.dto.response.*;
import com.rest.server.domain.aicompetency.entity.*;
import com.rest.server.domain.aicompetency.exception.*;
import com.rest.server.domain.aicompetency.repository.*;
import com.rest.server.global.exception.RestApiException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AiCommunityService {
    private static final Map<String, String> GAMES = Map.of(
            "rps", "가위바위보", "rotation", "도형 회전하기", "appointment", "약속 정하기",
            "path", "길 만들기", "number-press", "숫자 누르기", "nback", "도형 순서 기억하기",
            "cat-chase", "고양이 술래잡기", "count-compare", "개수 비교", "potion", "마법약 만들기");
    private final AiCompetencyActorRepository actors;
    private final AiCompetencyChatMessageRepository messages;
    private final AiCompetencyClearEventRepository clears;
    private final AiCommunityTicketService tickets;
    private final AiCommunityBroadcastClient broadcaster;
    private final Map<Long, Instant> nextMessageAt = new HashMap<>();

    @Transactional(readOnly = true)
    public AiCommunitySnapshot snapshot(AiCommunityIdentityService.Identity identity) {
        var chat = messages.findTop50ByOrderByIdDesc().stream().map(ChatMessageResponse::from)
                .sorted(Comparator.comparing(ChatMessageResponse::id)).toList();
        var feed = clears.findTop20ByOrderByIdDesc().stream().map(ClearEventResponse::from)
                .sorted(Comparator.comparing(ClearEventResponse::id)).toList();
        return new AiCommunitySnapshot(identity.viewer(), chat, feed, tickets.create());
    }

    @Transactional
    public ChatMessageResponse sendMessage(AiCommunityIdentityService.Identity identity, ChatMessageRequest request) {
        var actor = actors.lockById(identity.actorId()).orElseThrow();
        var existing = messages.findByActorIdAndClientMessageId(actor.getId(), request.clientMessageId());
        if (existing.isPresent()) return ChatMessageResponse.from(existing.get());
        String content = request.content().strip();
        if (content.isEmpty() || content.codePointCount(0, content.length()) > 300) {
            throw new RestApiException(AiCompetencyErrorCode.INVALID_REQUEST);
        }
        reserveMessage(actor.getId());
        var message = messages.saveAndFlush(AiCompetencyChatMessage.create(
                actor, identity.viewer().displayName(), request.clientMessageId(), content));
        var response = ChatMessageResponse.from(message);
        broadcaster.afterCommit("chat.message.created", "chat-message:" + message.getId(), message.getCreatedAt(), response);
        return response;
    }

    @Transactional
    public ClearEventResponse clearGame(AiCommunityIdentityService.Identity identity, String gameSlug, ClearEventRequest request) {
        String title = GAMES.get(gameSlug);
        if (title == null) throw new RestApiException(AiCompetencyErrorCode.INVALID_REQUEST);
        var actor = actors.lockById(identity.actorId()).orElseThrow();
        var existing = clears.findByActorIdAndClientCompletionId(actor.getId(), request.clientCompletionId());
        if (existing.isPresent()) return ClearEventResponse.from(existing.get());
        var event = clears.saveAndFlush(AiCompetencyClearEvent.create(actor,
                identity.viewer().displayName(), request.clientCompletionId(), gameSlug, title, request.mode()));
        var response = ClearEventResponse.from(event);
        broadcaster.afterCommit("game.clear.created", "game-clear:" + event.getId(), event.getCompletedAt(), response);
        return response;
    }

    private synchronized void reserveMessage(Long actorId) {
        Instant now = Instant.now();
        nextMessageAt.values().removeIf(expiry -> !expiry.isAfter(now));
        Instant next = nextMessageAt.get(actorId);
        if (next != null) {
            throw new AiChatRateLimitException(Math.max(1, (next.toEpochMilli() - now.toEpochMilli() + 999) / 1000));
        }
        nextMessageAt.put(actorId, now.plusSeconds(3));
    }
}

