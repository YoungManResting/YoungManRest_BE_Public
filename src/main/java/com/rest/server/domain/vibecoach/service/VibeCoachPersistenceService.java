package com.rest.server.domain.vibecoach.service;

import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.domain.vibecoach.entity.VibeCoachConversation;
import com.rest.server.domain.vibecoach.entity.VibeCoachProblem;
import com.rest.server.domain.vibecoach.entity.VibeCoachSubmission;
import com.rest.server.domain.vibecoach.exception.VibeCoachErrorCode;
import com.rest.server.domain.vibecoach.repository.VibeCoachConversationRepository;
import com.rest.server.domain.vibecoach.repository.VibeCoachProblemRepository;
import com.rest.server.domain.vibecoach.repository.VibeCoachSubmissionRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VibeCoachPersistenceService {

    private final UserRepository userRepository;
    private final VibeCoachProblemRepository problemRepository;
    private final VibeCoachConversationRepository conversationRepository;
    private final VibeCoachSubmissionRepository submissionRepository;

    @Transactional(readOnly = true)
    public ConversationContext conversation(UUID conversationId, Long userId, Long problemId) {
        VibeCoachConversation conversation = conversationRepository.findContext(conversationId)
                .orElseThrow(() -> new RestApiException(VibeCoachErrorCode.CONVERSATION_NOT_FOUND));
        validate(conversation, userId, problemId);
        return new ConversationContext(conversation.getOpenAiConversationId());
    }

    @Transactional
    public UUID create(Long userId, Long problemId, String openAiConversationId, String prompt,
            OpenAiVibeCoachClient.ReplyContent reply, String modelName) {
        User user = userId == null ? null : userRepository.findById(userId)
                .orElseThrow(() -> new RestApiException(VibeCoachErrorCode.CONVERSATION_FORBIDDEN));
        VibeCoachProblem problem = problemRepository.findByIdAndActiveTrueAndDeletedAtIsNull(problemId)
                .orElseThrow(() -> new RestApiException(VibeCoachErrorCode.PROBLEM_NOT_FOUND));
        VibeCoachConversation conversation = conversationRepository.save(
                VibeCoachConversation.create(user, problem, openAiConversationId));
        saveSubmission(conversation, prompt, reply, modelName);
        return conversation.getId();
    }

    @Transactional
    public void append(UUID conversationId, Long userId, Long problemId, String prompt,
            OpenAiVibeCoachClient.ReplyContent reply, String modelName) {
        VibeCoachConversation conversation = conversationRepository.findForUpdate(conversationId)
                .orElseThrow(() -> new RestApiException(VibeCoachErrorCode.CONVERSATION_NOT_FOUND));
        validate(conversation, userId, problemId);
        saveSubmission(conversation, prompt, reply, modelName);
    }

    private void saveSubmission(VibeCoachConversation conversation, String prompt,
            OpenAiVibeCoachClient.ReplyContent reply, String modelName) {
        int attemptNo = conversation.recordScore(reply.score());
        submissionRepository.save(VibeCoachSubmission.create(
                conversation,
                attemptNo,
                prompt,
                reply.answer(),
                reply.evaluation(),
                reply.score(),
                modelName));
    }

    private void validate(VibeCoachConversation conversation, Long userId, Long problemId) {
        if (conversation.getUser() != null && !Objects.equals(conversation.getUser().getId(), userId)) {
            throw new RestApiException(VibeCoachErrorCode.CONVERSATION_FORBIDDEN);
        }
        if (!Objects.equals(conversation.getProblem().getId(), problemId)) {
            throw new RestApiException(VibeCoachErrorCode.CONVERSATION_PROBLEM_MISMATCH);
        }
    }

    public record ConversationContext(String openAiConversationId) {
    }
}
