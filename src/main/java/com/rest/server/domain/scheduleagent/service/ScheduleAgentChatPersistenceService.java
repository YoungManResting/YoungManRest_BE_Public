package com.rest.server.domain.scheduleagent.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.scheduleagent.entity.ScheduleAgentChatMessage;
import com.rest.server.domain.scheduleagent.entity.ScheduleAgentChatRole;
import com.rest.server.domain.scheduleagent.exception.ScheduleAgentErrorCode;
import com.rest.server.domain.scheduleagent.repository.ScheduleAgentChatMessageRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ScheduleAgentChatPersistenceService {

    private final ScheduleAgentChatMessageRepository messageRepository;
    private final StudyGroupMemberRepository studyGroupMemberRepository;

    @Transactional
    public List<StoredMessage> startTurn(UUID sessionId, Long studyGroupId, Long userId, String content) {
        StudyGroupMember member = requireActiveMember(studyGroupId, userId);
        List<ScheduleAgentChatMessage> recent = new ArrayList<>(
                messageRepository.findTop20BySessionIdAndStudyGroupIdAndUserIdOrderByIdDesc(
                        sessionId,
                        studyGroupId,
                        userId));
        Collections.reverse(recent);
        messageRepository.save(ScheduleAgentChatMessage.create(
                sessionId,
                member.getStudyGroup(),
                member.getUser(),
                ScheduleAgentChatRole.USER,
                content));
        return recent.stream()
                .map(message -> new StoredMessage(message.getRole(), message.getContent()))
                .toList();
    }

    @Transactional
    public void saveAssistant(UUID sessionId, Long studyGroupId, Long userId, String content) {
        StudyGroupMember member = requireActiveMember(studyGroupId, userId);
        messageRepository.save(ScheduleAgentChatMessage.create(
                sessionId,
                member.getStudyGroup(),
                member.getUser(),
                ScheduleAgentChatRole.ASSISTANT,
                content));
    }

    private StudyGroupMember requireActiveMember(Long studyGroupId, Long userId) {
        StudyGroupMember member = studyGroupMemberRepository
                .findByStudyGroupIdAndUserIdAndDeletedAtIsNull(studyGroupId, userId)
                .orElseThrow(() -> new RestApiException(ScheduleAgentErrorCode.FORBIDDEN));
        if (member.getStatus() != StudyGroupMemberStatus.ACTIVE) {
            throw new RestApiException(ScheduleAgentErrorCode.FORBIDDEN);
        }
        return member;
    }

    public record StoredMessage(ScheduleAgentChatRole role, String content) {
    }
}
