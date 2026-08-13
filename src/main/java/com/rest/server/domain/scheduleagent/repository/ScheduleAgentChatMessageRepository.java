package com.rest.server.domain.scheduleagent.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.scheduleagent.entity.ScheduleAgentChatMessage;

public interface ScheduleAgentChatMessageRepository extends JpaRepository<ScheduleAgentChatMessage, Long> {

    List<ScheduleAgentChatMessage> findTop20BySessionIdAndStudyGroupIdAndUserIdOrderByIdDesc(
            UUID sessionId,
            Long studyGroupId,
            Long userId);
}
