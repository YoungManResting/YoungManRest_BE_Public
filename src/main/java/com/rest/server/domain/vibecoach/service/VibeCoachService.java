package com.rest.server.domain.vibecoach.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.vibecoach.dto.request.VibeCoachMessageRequest;
import com.rest.server.domain.vibecoach.dto.response.VibeCoachMessageResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VibeCoachService {

    private final OpenAiVibeCoachClient openAiClient;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public VibeCoachMessageResponse chat(VibeCoachMessageRequest request) {
        OpenAiVibeCoachClient.Reply reply = openAiClient.complete(request.conversationId(), request.message());
        return new VibeCoachMessageResponse(
                reply.conversationId(),
                reply.content().answer(),
                reply.content().evaluation(),
                reply.content().score());
    }
}
