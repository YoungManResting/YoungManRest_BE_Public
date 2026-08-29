package com.rest.server.domain.community.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rest.server.domain.community.entity.CommunityAttachment;

public interface CommunityAttachmentRepository extends JpaRepository<CommunityAttachment, Long> {

    List<CommunityAttachment> findByIdInAndUploaderIdAndPostIsNullAndDeletedAtIsNull(
            Collection<Long> ids,
            Long uploaderId);
}
