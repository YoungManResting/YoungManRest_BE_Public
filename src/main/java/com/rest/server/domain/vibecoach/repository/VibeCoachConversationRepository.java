package com.rest.server.domain.vibecoach.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.vibecoach.entity.VibeCoachConversation;

import jakarta.persistence.LockModeType;

public interface VibeCoachConversationRepository extends JpaRepository<VibeCoachConversation, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select conversation
            from VibeCoachConversation conversation
            join fetch conversation.problem
            left join fetch conversation.user
            where conversation.id = :id
            """)
    Optional<VibeCoachConversation> findForUpdate(@Param("id") UUID id);

    @Query("""
            select conversation
            from VibeCoachConversation conversation
            join fetch conversation.problem
            left join fetch conversation.user
            where conversation.id = :id
            """)
    Optional<VibeCoachConversation> findContext(@Param("id") UUID id);
}
