package com.rest.server.domain.aicompetency.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.rest.server.domain.aicompetency.entity.AiCompetencyChatMessage;

public interface AiCompetencyChatMessageRepository extends JpaRepository<AiCompetencyChatMessage, Long> {
    @EntityGraph(attributePaths = "actor")
    List<AiCompetencyChatMessage> findTop50ByOrderByIdDesc();
    Optional<AiCompetencyChatMessage> findByActorIdAndClientMessageId(Long actorId, UUID clientMessageId);
}

