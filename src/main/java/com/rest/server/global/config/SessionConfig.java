package com.rest.server.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.CookieHttpSessionIdResolver;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.session.web.http.HeaderHttpSessionIdResolver;
import org.springframework.session.web.http.HttpSessionIdResolver;

@Configuration(proxyBeanMethods = false)
public class SessionConfig {

    @Bean
    public CookieSerializer cookieSerializer(
            @Value("${server.servlet.session.cookie.secure}") boolean secureCookie,
            @Value("${server.servlet.session.cookie.same-site}") String sameSite) {
        DefaultCookieSerializer cookieSerializer = new DefaultCookieSerializer();
        cookieSerializer.setCookieName("SESSION");
        cookieSerializer.setCookiePath("/");
        cookieSerializer.setUseHttpOnlyCookie(true);
        cookieSerializer.setUseSecureCookie(secureCookie);
        cookieSerializer.setUseBase64Encoding(false);
        cookieSerializer.setSameSite(sameSite);
        return cookieSerializer;
    }

    @Bean
    public HttpSessionIdResolver httpSessionIdResolver(CookieSerializer cookieSerializer) {
        CookieHttpSessionIdResolver cookieResolver = new CookieHttpSessionIdResolver();
        cookieResolver.setCookieSerializer(cookieSerializer);
        return new MobileAwareHttpSessionIdResolver(
                cookieResolver,
                HeaderHttpSessionIdResolver.xAuthToken());
    }
}
