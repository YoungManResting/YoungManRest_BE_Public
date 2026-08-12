package com.rest.server.domain.studygroup.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;

public interface StudyGroupMemberRepository extends JpaRepository<StudyGroupMember, Long> {

    Optional<StudyGroupMember> findByStudyGroupIdAndUserIdAndDeletedAtIsNull(Long studyGroupId, Long userId);

    long countByStudyGroupIdAndStatusAndDeletedAtIsNull(
            Long studyGroupId,
            StudyGroupMemberStatus status);
}
