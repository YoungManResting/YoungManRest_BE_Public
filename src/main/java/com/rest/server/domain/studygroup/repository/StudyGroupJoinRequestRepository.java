package com.rest.server.domain.studygroup.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.studygroup.entity.StudyGroupJoinRequest;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupJoinRequestStatus;

public interface StudyGroupJoinRequestRepository extends JpaRepository<StudyGroupJoinRequest, Long> {

    List<StudyGroupJoinRequest> findByStudyGroupIdAndDeletedAtIsNull(Long studyGroupId);

    @EntityGraph(attributePaths = {"studyGroup", "applicant"})
    List<StudyGroupJoinRequest> findByStudyGroupIdAndStatusAndDeletedAtIsNullOrderByRequestedAtDesc(
            Long studyGroupId,
            StudyGroupJoinRequestStatus status);

    @EntityGraph(attributePaths = {"studyGroup", "applicant"})
    List<StudyGroupJoinRequest> findByApplicantIdAndStatusAndDeletedAtIsNullOrderByRequestedAtDesc(
            Long applicantId,
            StudyGroupJoinRequestStatus status);

    Optional<StudyGroupJoinRequest> findByStudyGroupIdAndApplicantIdAndDeletedAtIsNull(
            Long studyGroupId,
            Long applicantId);

    Optional<StudyGroupJoinRequest> findByIdAndStatusAndDeletedAtIsNull(
            Long id,
            StudyGroupJoinRequestStatus status);

    Optional<StudyGroupJoinRequest> findByIdAndApplicantIdAndStatusAndDeletedAtIsNull(
            Long id,
            Long applicantId,
            StudyGroupJoinRequestStatus status);
}
