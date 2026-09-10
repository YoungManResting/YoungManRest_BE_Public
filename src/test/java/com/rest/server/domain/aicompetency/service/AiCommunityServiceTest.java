package com.rest.server.domain.aicompetency.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.rest.server.global.support.ApiSupport;
import com.rest.server.domain.aicompetency.dto.request.*;
import com.rest.server.domain.aicompetency.exception.AiChatRateLimitException;
import com.rest.server.domain.aicompetency.repository.*;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;

class AiCommunityServiceTest extends ApiSupport {
    @Autowired AiCommunityIdentityService identities;
    @Autowired AiCommunityService community;
    @Autowired AiCompetencyActorRepository actors;
    @Autowired AiCompetencyChatMessageRepository messages;
    @Autowired UserRepository users;
    @MockitoBean AiCommunityBroadcastClient broadcaster;

    @Test
    void guestCookieRestoresIdentityAndAccountRemainsSeparate() {
        var guest = identities.resolve(null, null);
        var restored = identities.resolve(null, guest.newGuestToken());
        assertThat(restored.actorId()).isEqualTo(guest.actorId());
        assertThat(restored.newGuestToken()).isNull();
        assertThat(actors.findById(guest.actorId()).orElseThrow().getGuestTokenHash())
                .hasSize(64).isNotEqualTo(guest.newGuestToken());
        var user = users.saveAndFlush(User.create("테스트" + UUID.randomUUID().toString().substring(0, 8)));
        var loggedIn = identities.resolve(user.getId(), guest.newGuestToken());
        assertThat(loggedIn.actorId()).isNotEqualTo(guest.actorId());
        assertThat(loggedIn.viewer().displayName()).isEqualTo(user.getNickname());
        assertThat(identities.resolve(null, guest.newGuestToken()).actorId()).isEqualTo(guest.actorId());
    }

    @Test
    void messageRetryReturnsExistingBeforeRateLimitAndConcurrentRequestsDeduplicate() throws Exception {
        var actor = identities.resolve(null, null);
        var request = new ChatMessageRequest(UUID.randomUUID(), "  안녕하세요  ");
        try (var executor = Executors.newFixedThreadPool(2)) {
            var results = executor.invokeAll(List.of(
                    () -> community.sendMessage(actor, request),
                    () -> community.sendMessage(actor, request)));
            assertThat(results.get(0).get()).isEqualTo(results.get(1).get());
        }
        var saved = community.sendMessage(actor, request);
        assertThat(saved.createdAt().getNano() % 1000).isZero();
        assertThat(saved.content()).isEqualTo("안녕하세요");
        assertThatThrownBy(() -> community.sendMessage(actor, new ChatMessageRequest(UUID.randomUUID(), "다음")))
                .isInstanceOf(AiChatRateLimitException.class);
        verify(broadcaster, times(1)).afterCommit(eq("chat.message.created"),
                eq("chat-message:" + saved.id()), any(), any());
    }

    @Test
    void allGamesAndModesProduceClearEventsWithoutScores() {
        var actor = identities.resolve(null, null);
        for (String game : List.of("rps", "rotation", "appointment", "path", "number-press",
                "nback", "cat-chase", "count-compare", "potion")) {
            for (String mode : List.of("practice", "real")) {
                var request = new ClearEventRequest(UUID.randomUUID(), mode);
                var event = community.clearGame(actor, game, request);
                assertThat(event.completedAt().getNano() % 1000).isZero();
                assertThat(community.clearGame(actor, game, request)).isEqualTo(event);
                assertThat(event.gameSlug()).isEqualTo(game);
                assertThat(event.mode()).isEqualTo(mode);
            }
        }
        assertThat(community.snapshot(actor).clearEvents()).hasSizeLessThanOrEqualTo(20);
    }

    @Test
    void validatesTrimmedUnicodeLengthAndDoesNotFilterWords() {
        var actor = identities.resolve(null, null);
        assertThatThrownBy(() -> community.sendMessage(actor, new ChatMessageRequest(UUID.randomUUID(), " ".repeat(10))))
                .isInstanceOf(com.rest.server.global.exception.RestApiException.class);
        assertThatThrownBy(() -> community.sendMessage(actor, new ChatMessageRequest(UUID.randomUUID(), "가".repeat(301))))
                .isInstanceOf(com.rest.server.global.exception.RestApiException.class);
        assertThat(community.sendMessage(actor, new ChatMessageRequest(UUID.randomUUID(), "😀".repeat(300))).content())
                .isEqualTo("😀".repeat(300));
    }
}
