package com.rest.server.domain.portfolio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.rest.server.domain.portfolio.entity.Portfolio;
import com.rest.server.domain.portfolio.exception.PortfolioErrorCode;
import com.rest.server.domain.portfolio.repository.PortfolioRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PortfolioService portfolioService;

    @Test
    void createsPortfolioWhenTheUserSavesForTheFirstTime() {
        User user = User.create("사용자");
        ReflectionTestUtils.setField(user, "id", 1L);
        var content = JsonNodeFactory.instance.objectNode().put("type", "doc");
        when(portfolioRepository.findByUserIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(portfolioRepository.save(any(Portfolio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = portfolioService.savePortfolio(1L, "  나의 포트폴리오  ", content);

        assertThat(response.title()).isEqualTo("나의 포트폴리오");
        assertThat(response.content()).isEqualTo(content);
        assertThat(response.published()).isFalse();
    }

    @Test
    void doesNotReturnUnpublishedPortfolioToThePublic() {
        when(portfolioRepository.findByUserIdAndPublishedTrueAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> portfolioService.getPublicPortfolio(1L))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(PortfolioErrorCode.NOT_FOUND);
    }
}
