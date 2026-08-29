package com.rest.server.domain.studygroup.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;

public interface StudyGroupMemberRepository extends JpaRepository<StudyGroupMember, Long> {

    Optional<StudyGroupMember> findByStudyGroupIdAndUserIdAndDeletedAtIsNull(Long studyGroupId, Long userId);

    Optional<StudyGroupMember> findFirstByStudyGroupIdAndStatusAndUserIdNotAndDeletedAtIsNullOrderByJoinedAtAsc(
            Long studyGroupId,
            StudyGroupMemberStatus status,
            Long userId);

    @EntityGraph(attributePaths = "user")
    List<StudyGroupMember> findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByJoinedAtAsc(
            Long studyGroupId,
            StudyGroupMemberStatus status);

    Optional<StudyGroupMember> findByIdAndUserIdAndStatusAndDeletedAtIsNull(
            Long id,
            Long userId,
            StudyGroupMemberStatus status);

    List<StudyGroupMember> findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByCreatedAtDesc(
            Long studyGroupId,
            StudyGroupMemberStatus status);

    @Query("""
            select member
            from StudyGroupMember member
            join fetch member.studyGroup studyGroup
            where member.user.id = :userId
              and member.status = :status
              and member.deletedAt is null
              and studyGroup.deletedAt is null
            order by member.createdAt desc
            """)
    List<StudyGroupMember> findReceivedInvitations(
            @Param("userId") Long userId,
            @Param("status") StudyGroupMemberStatus status);

    long countByStudyGroupIdAndStatusAndDeletedAtIsNull(
            Long studyGroupId,
            StudyGroupMemberStatus status);
}
