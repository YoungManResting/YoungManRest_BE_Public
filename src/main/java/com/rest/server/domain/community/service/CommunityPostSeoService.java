package com.rest.server.domain.community.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.community.entity.CommunityPost;
import com.rest.server.domain.community.exception.CommunityErrorCode;
import com.rest.server.domain.community.repository.CommunityPostRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommunityPostSeoService {

    private final CommunityPostRepository communityPostRepository;
    private final CommunityPostSeoClient communityPostSeoClient;

    @Async
    @Transactional
    public void generateAndSave(Long postId) {
        CommunityPost post = communityPostRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new RestApiException(CommunityErrorCode.NOT_FOUND_POST));
        CommunityPostSeoClient.CommunityPostSeo seo = communityPostSeoClient.generate(post.getTitle(), post.getContent());
        post.applySeo(
                seo.seoSlug(),
                seo.primaryKeywords(),
                seo.metaDescription(),
                seo.faqs(),
                seo.aiSummary());
    }
}
