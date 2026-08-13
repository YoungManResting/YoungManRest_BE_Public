package com.rest.server.domain.codeexecution.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.codeexecution.entity.CodeExecution;

public interface CodeExecutionRepository extends JpaRepository<CodeExecution, Long> {
}
