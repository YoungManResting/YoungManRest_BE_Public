package com.rest.server.domain.studygroup.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.studygroup.entity.StudyGroupInvitation;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupInvitationStatus;

public interface StudyGroupInvitationRepository extends JpaRepository<StudyGroupInvitation, Long> {

    List<StudyGroupInvitation> findByStudyGroupIdAndDeletedAtIsNull(Long studyGroupId);

    @EntityGraph(attributePaths = {"studyGroup", "invitedUser"})
    List<StudyGroupInvitation> findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderBySentAtDesc(
            Long studyGroupId,
            StudyGroupInvitationStatus status);

    @EntityGraph(attributePaths = {"studyGroup", "invitedUser"})
    List<StudyGroupInvitation> findByInvitedUserIdAndStatusAndDeletedAtIsNullOrderBySentAtDesc(
            Long invitedUserId,
            StudyGroupInvitationStatus status);

    Optional<StudyGroupInvitation> findByStudyGroupIdAndInvitedUserIdAndDeletedAtIsNull(
            Long studyGroupId,
            Long invitedUserId);

    Optional<StudyGroupInvitation> findByIdAndInvitedUserIdAndStatusAndDeletedAtIsNull(
            Long id,
            Long invitedUserId,
            StudyGroupInvitationStatus status);
}
