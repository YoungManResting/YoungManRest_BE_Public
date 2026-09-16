package com.rest.server.domain.vibecoach.service;

import org.springframework.stereotype.Service;
import java.util.UUID;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.vibecoach.dto.request.VibeCoachMessageRequest;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachMessageResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VibeCoachService {

    private final OpenAiVibeCoachClient openAiClient;
    private final VibeCoachProblemService problemService;
    private final VibeCoachPersistenceService persistenceService;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public VibeCoachMessageResponse chat(Long userId, VibeCoachMessageRequest request) {
        VibeCoachTaskData task = problemService.task(request.problemId());
        boolean firstTurn = request.conversationId() == null;
        String openAiConversationId = firstTurn
                ? null
                : persistenceService.conversation(
                        request.conversationId(), userId, request.problemId()).openAiConversationId();
        OpenAiVibeCoachClient.Reply reply = openAiClient.complete(openAiConversationId, task, request.message());
        UUID conversationId;
        if (firstTurn) {
            conversationId = persistenceService.create(
                    userId,
                    request.problemId(),
                    reply.conversationId(),
                    request.message(),
                    reply.content(),
                    reply.modelName());
        } else {
            conversationId = request.conversationId();
            persistenceService.append(
                    conversationId,
                    userId,
                    request.problemId(),
                    request.message(),
                    reply.content(),
                    reply.modelName());
        }
        return new VibeCoachMessageResponse(
                conversationId,
                reply.content().answer(),
                reply.content().evaluation(),
                reply.content().score());
    }
}
