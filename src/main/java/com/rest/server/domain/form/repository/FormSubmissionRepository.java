package com.rest.server.domain.form.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.form.entity.FormSubmission;

public interface FormSubmissionRepository extends JpaRepository<FormSubmission, Long> {

    List<FormSubmission> findByFormIdOrderByIdDesc(Long formId);

    long countByIpAddressAndCreatedAtGreaterThanEqual(String ipAddress, Instant since);
}
