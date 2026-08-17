package com.rest.server.domain.form.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.form.entity.Form;

public interface FormRepository extends JpaRepository<Form, Long> {

    List<Form> findByDeletedAtIsNullOrderByIdDesc();

    Optional<Form> findByIdAndDeletedAtIsNull(Long id);

    Optional<Form> findBySlugAndDeletedAtIsNull(String slug);

    boolean existsBySlugAndDeletedAtIsNull(String slug);

    boolean existsBySlugAndIdNotAndDeletedAtIsNull(String slug, Long id);
}
