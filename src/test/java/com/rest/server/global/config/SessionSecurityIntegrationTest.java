package com.rest.server.global.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.auth.dto.response.CsrfTokenResponse;
import com.rest.server.global.support.ApiSupport;

import jakarta.servlet.http.Cookie;

@AutoConfigureMockMvc
class SessionSecurityIntegrationTest extends ApiSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate;

    @Value("${spring.session.timeout}")
    private Duration sessionTimeout;

    @BeforeEach
    void clearRedis() {
        stringRedisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Void>) connection -> {
            connection.serverCommands().flushDb();
            return null;
        });
    }

    @Test
    void csrfTokenIsStoredInRedisSessionAndLogoutDeletesIt() throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("SESSION"))
                .andReturn();

        Cookie sessionCookie = csrfResult.getResponse().getCookie("SESSION");
        CsrfTokenResponse csrfToken = objectMapper.readValue(
                csrfResult.getResponse().getContentAsByteArray(),
                CsrfTokenResponse.class);

        assertThat(sessionCookie).isNotNull();
        assertThat(csrfResult.getResponse().getHeader("Set-Cookie"))
                .contains("SESSION=")
                .contains("HttpOnly")
                .contains("SameSite=Lax");
        assertThat(csrfResult.getResponse().getHeaders("Set-Cookie"))
                .allMatch(header -> !header.startsWith("XSRF-TOKEN="));
        assertThat(stringRedisTemplate.hasKey("spring:session:sessions:" + sessionCookie.getValue()))
                .isTrue();
        assertThat(sessionTimeout).isEqualTo(Duration.ofDays(7));

        mockMvc.perform(post("/api/auth/logout")
                        .cookie(sessionCookie)
                        .header(csrfToken.headerName(), csrfToken.token()))
                .andExpect(status().isNoContent());

        assertThat(stringRedisTemplate.hasKey("spring:session:sessions:" + sessionCookie.getValue()))
                .isFalse();
    }

    @Test
    void githubAuthorizationCreatesRedisBackedSessionCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/oauth2/authorization/github"))
                .andExpect(status().is3xxRedirection())
                .andExpect(cookie().exists("SESSION"))
                .andReturn();

        Cookie sessionCookie = result.getResponse().getCookie("SESSION");
        assertThat(result.getResponse().getRedirectedUrl())
                .startsWith("https://github.com/login/oauth/authorize?");
        assertThat(sessionCookie).isNotNull();
        assertThat(stringRedisTemplate.hasKey("spring:session:sessions:" + sessionCookie.getValue()))
                .isTrue();
    }

    @Test
    void logoutRequiresCsrfToken() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void frontendOriginCanSendCredentialedCsrfRequests() throws Exception {
        mockMvc.perform(options("/api/auth/logout")
                        .header("Origin", "http://localhost:3010")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "X-CSRF-TOKEN"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3010"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }
}
