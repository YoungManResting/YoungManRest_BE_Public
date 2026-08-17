package com.rest.server.global.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.rest.server.domain.auth.security.ApplicationUserPrincipal;
import com.rest.server.domain.user.service.UserActivityService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 로그인 사용자의 마지막 활동 시각을 기록한다. 컨트롤러 트랜잭션이 시작되기 전에
 * 별도 트랜잭션으로 커밋되므로 조회 요청의 읽기 전용 경계를 건드리지 않는다.
 */
@Component
@RequiredArgsConstructor
public class UserActivityInterceptor implements HandlerInterceptor {

    private final UserActivityService userActivityService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof ApplicationUserPrincipal principal
                && principal.userId() != null) {
            userActivityService.recordActivity(principal.userId());
        }
        return true;
    }
}
