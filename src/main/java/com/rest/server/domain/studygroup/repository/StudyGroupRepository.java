package com.rest.server.domain.studygroup.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rest.server.domain.studygroup.entity.StudyGroup;

import jakarta.persistence.LockModeType;

public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {

    Optional<StudyGroup> findByIdAndDeletedAtIsNull(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select studyGroup from StudyGroup studyGroup where studyGroup.id = :id and studyGroup.deletedAt is null")
    Optional<StudyGroup> lockByIdAndDeletedAtIsNull(@Param("id") Long id);

    @Query("""
            select studyGroup
            from StudyGroupMember member
            join member.studyGroup studyGroup
            where member.user.id = :userId
              and member.deletedAt is null
              and studyGroup.deletedAt is null
              and (:cursor is null or studyGroup.id < :cursor)
            order by studyGroup.id desc
            """)
    List<StudyGroup> findJoinedStudyGroups(
            @Param("userId") Long userId,
            @Param("cursor") Long cursor,
            Pageable pageable);

    @Query("""
            select studyGroup
            from StudyGroup studyGroup
            where studyGroup.privateValue = 0
              and studyGroup.deletedAt is null
              and (
                  :userId is null
                  or not exists (
                      select member
                      from StudyGroupMember member
                      where member.studyGroup = studyGroup
                        and member.user.id = :userId
                        and member.deletedAt is null
                  )
              )
              and (:cursor is null or studyGroup.id < :cursor)
            order by studyGroup.id desc
            """)
    List<StudyGroup> findPublicStudyGroups(
            @Param("userId") Long userId,
            @Param("cursor") Long cursor,
            Pageable pageable);
}
