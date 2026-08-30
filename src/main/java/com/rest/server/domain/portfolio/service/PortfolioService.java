package com.rest.server.domain.portfolio.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.rest.server.domain.portfolio.dto.response.PortfolioResponse;
import com.rest.server.domain.portfolio.entity.Portfolio;
import com.rest.server.domain.portfolio.exception.PortfolioErrorCode;
import com.rest.server.domain.portfolio.repository.PortfolioRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.exception.UserErrorCode;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PortfolioResponse getOwnPortfolio(Long userId) {
        return PortfolioResponse.from(findOwnPortfolio(userId));
    }

    @Transactional(readOnly = true)
    public PortfolioResponse getPublicPortfolio(Long userId) {
        Portfolio portfolio = portfolioRepository.findByUserIdAndPublishedTrueAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(PortfolioErrorCode.NOT_FOUND));
        return PortfolioResponse.from(portfolio);
    }

    @Transactional
    public PortfolioResponse savePortfolio(Long userId, String title, JsonNode content) {
        Portfolio portfolio = portfolioRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseGet(() -> Portfolio.create(findUser(userId), title.trim(), content));
        portfolio.update(title.trim(), content);
        return PortfolioResponse.from(portfolioRepository.save(portfolio));
    }

    @Transactional
    public PortfolioResponse updateVisibility(Long userId, boolean published) {
        Portfolio portfolio = findOwnPortfolio(userId);
        portfolio.updatePublished(published);
        return PortfolioResponse.from(portfolio);
    }

    private Portfolio findOwnPortfolio(Long userId) {
        return portfolioRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(PortfolioErrorCode.NOT_FOUND));
    }

    private User findUser(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new RestApiException(UserErrorCode.NOT_FOUND_USER));
    }
}
