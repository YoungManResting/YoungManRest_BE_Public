package com.rest.server.domain.aicompetency.repository;

import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import com.rest.server.domain.aicompetency.entity.AiCompetencyActor;

public interface AiCompetencyActorRepository extends JpaRepository<AiCompetencyActor, Long> {
    Optional<AiCompetencyActor> findByUserId(Long userId);
    Optional<AiCompetencyActor> findByGuestTokenHash(String hash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select actor from AiCompetencyActor actor where actor.id = :id")
    Optional<AiCompetencyActor> lockById(Long id);

    @Modifying
    @Query(value = """
            INSERT INTO ai_competency_actor (actor_key, user_id, avatar_number)
            VALUES (:key, :userId, :avatar)
            ON CONFLICT (user_id) DO NOTHING
            """, nativeQuery = true)
    void insertUserActor(UUID key, Long userId, int avatar);
}
