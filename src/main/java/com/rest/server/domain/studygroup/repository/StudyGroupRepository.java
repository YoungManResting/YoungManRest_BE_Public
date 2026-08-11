package com.rest.server.domain.studygroup.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.studygroup.entity.StudyGroup;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;

public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {

    Optional<StudyGroup> findByIdAndDeletedAtIsNull(Long id);

    @Query("""
            select studyGroup
            from StudyGroupMember member
            join member.studyGroup studyGroup
            where member.user.id = :userId
              and member.status = :status
              and member.deletedAt is null
              and studyGroup.deletedAt is null
              and (:cursor is null or studyGroup.id < :cursor)
            order by studyGroup.id desc
            """)
    List<StudyGroup> findJoinedStudyGroups(
            @Param("userId") Long userId,
            @Param("status") StudyGroupMemberStatus status,
            @Param("cursor") Long cursor,
            Pageable pageable);
}
