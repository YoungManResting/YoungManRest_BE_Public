package com.rest.server.domain.aicompetency.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.rest.server.domain.aicompetency.entity.AiCompetencyClearEvent;

public interface AiCompetencyClearEventRepository extends JpaRepository<AiCompetencyClearEvent, Long> {
    @EntityGraph(attributePaths = "actor")
    List<AiCompetencyClearEvent> findTop20ByOrderByIdDesc();
    Optional<AiCompetencyClearEvent> findByActorIdAndClientCompletionId(Long actorId, UUID clientCompletionId);
}

