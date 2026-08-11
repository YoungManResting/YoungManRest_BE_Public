package com.rest.server.global.config;

import java.util.List;

import org.springframework.session.web.http.HttpSessionIdResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

final class MobileAwareHttpSessionIdResolver implements HttpSessionIdResolver {

    private static final String MOBILE_SESSION_HEADER = "X-Auth-Token";
    private static final String MOBILE_SESSION_EXCHANGE_PATH = "/api/mobile/auth/session";

    private final HttpSessionIdResolver cookieResolver;
    private final HttpSessionIdResolver headerResolver;

    MobileAwareHttpSessionIdResolver(
            HttpSessionIdResolver cookieResolver,
            HttpSessionIdResolver headerResolver) {
        this.cookieResolver = cookieResolver;
        this.headerResolver = headerResolver;
    }

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        return useHeader(request)
                ? headerResolver.resolveSessionIds(request)
                : cookieResolver.resolveSessionIds(request);
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
        resolver(request).setSessionId(request, response, sessionId);
    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        resolver(request).expireSession(request, response);
    }

    private HttpSessionIdResolver resolver(HttpServletRequest request) {
        return useHeader(request) ? headerResolver : cookieResolver;
    }

    private boolean useHeader(HttpServletRequest request) {
        return request.getHeader(MOBILE_SESSION_HEADER) != null
                || MOBILE_SESSION_EXCHANGE_PATH.equals(request.getRequestURI());
    }
}
