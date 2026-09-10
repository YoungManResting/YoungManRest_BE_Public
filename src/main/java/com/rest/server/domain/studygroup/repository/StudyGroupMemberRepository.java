package com.rest.server.domain.studygroup.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;

public interface StudyGroupMemberRepository extends JpaRepository<StudyGroupMember, Long> {

    Optional<StudyGroupMember> findByStudyGroupIdAndUserIdAndDeletedAtIsNull(Long studyGroupId, Long userId);

    Optional<StudyGroupMember> findFirstByStudyGroupIdAndUserIdNotAndDeletedAtIsNullOrderByJoinedAtAsc(
            Long studyGroupId,
            Long userId);

    @EntityGraph(attributePaths = "user")
    List<StudyGroupMember> findByStudyGroupIdAndDeletedAtIsNullOrderByJoinedAtAsc(Long studyGroupId);

    long countByStudyGroupIdAndDeletedAtIsNull(Long studyGroupId);
}
