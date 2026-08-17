package com.rest.server.global.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.server.domain.auth.dto.response.CsrfTokenResponse;
import com.rest.server.domain.auth.service.MobileAuthService;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.support.ApiSupport;

import jakarta.servlet.http.Cookie;

@AutoConfigureMockMvc
class SessionSecurityIntegrationTest extends ApiSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MobileAuthService mobileAuthService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private org.springframework.data.redis.core.StringRedisTemplate stringRedisTemplate;

    @Value("${spring.session.timeout}")
    private Duration sessionTimeout;

    @Value("${app.frontend-url}")
    private String frontendUrl;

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
                .startsWith("https://github.com/login/oauth/authorize?")
                .contains("redirect_uri=http://127.0.0.1:3010/api/auth/oauth2/callback/github");
        assertThat(sessionCookie).isNotNull();
        assertThat(stringRedisTemplate.hasKey("spring:session:sessions:" + sessionCookie.getValue()))
                .isTrue();
    }

    @Test
    void mobileAuthorizationRedirectStaysOnFrontendOrigin() throws Exception {
        mockMvc.perform(get("/api/mobile/auth/oauth2/authorization/google")
                        .param("state", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
                        .param("code_challenge", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb")
                        .param("redirect_uri", "rested-dev://auth/callback"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("http://127.0.0.1:3010/oauth2/authorization/google"));
    }

    @Test
    void googleAuthorizationUsesOidcAndCommonCallback() throws Exception {
        mockMvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(
                        "Location",
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.startsWith("https://accounts.google.com/o/oauth2/v2/auth?"),
                                org.hamcrest.Matchers.containsString("scope=openid%20profile%20email"),
                                org.hamcrest.Matchers.containsString(
                                        "redirect_uri=http://127.0.0.1:3010/api/auth/oauth2/callback/google"))));
    }

    @Test
    void appleAuthorizationUsesFormPostAndConfiguredHttpsCallback() throws Exception {
        mockMvc.perform(get("/oauth2/authorization/apple"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(
                        "Location",
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.startsWith("https://appleid.apple.com/auth/authorize?"),
                                org.hamcrest.Matchers.containsString("response_mode=form_post"),
                                org.hamcrest.Matchers.containsString(
                                        "redirect_uri=https://dev.xn--os4bm5dj7a.com/api/auth/oauth2/callback/apple"))));
    }

    @Test
    void appleFormPostCallbackIsExcludedFromCsrfProtection() throws Exception {
        mockMvc.perform(post("/api/auth/oauth2/callback/apple")
                        .header("Origin", "https://appleid.apple.com")
                        .param("code", "invalid-code")
                        .param("state", "invalid-state"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://appleid.apple.com"))
                .andExpect(header().string("Location", "http://127.0.0.1:3010/login?error=oauth-login"));
    }

    @Test
    void csrfExceptionDoesNotApplyToOtherProviderCallbacks() throws Exception {
        mockMvc.perform(post("/api/auth/oauth2/callback/google")
                        .param("code", "invalid-code")
                        .param("state", "invalid-state"))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutRequiresCsrfToken() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void frontendOriginCanSendCredentialedCsrfRequests() throws Exception {
        mockMvc.perform(options("/api/auth/logout")
                        .header("Origin", "http://127.0.0.1:3010")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "X-CSRF-TOKEN"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:3010"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void mobileSessionUsesHeaderAndIsIndependentFromWebSession() throws Exception {
        User user = userRepository.save(User.create("모바일사용자"));
        String state = "a".repeat(43);
        String verifier = "b".repeat(64);
        String challenge = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256")
                        .digest(verifier.getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
        MockHttpSession loginSession = new MockHttpSession();
        mobileAuthService.begin(loginSession, state, challenge, "rested-dev://auth/callback");
        String redirectUrl = mobileAuthService.issueCode(loginSession, user.getId());
        String code = org.springframework.web.util.UriComponentsBuilder.fromUriString(redirectUrl)
                .build()
                .getQueryParams()
                .getFirst("code");

        MvcResult exchangeResult = mockMvc.perform(post("/api/mobile/auth/session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(java.util.Map.of(
                                "code", code,
                                "state", state,
                                "codeVerifier", verifier))))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Auth-Token"))
                .andExpect(cookie().doesNotExist("SESSION"))
                .andExpect(jsonPath("$.authenticated").value(true))
                .andReturn();
        String mobileSession = exchangeResult.getResponse().getHeader("X-Auth-Token");

        MvcResult webviewSessionResult = mockMvc.perform(get("/api/mobile/auth/webview")
                        .param("returnTo", "/webview/mypage")
                        .header("X-Auth-Token", mobileSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(frontendUrl + "/webview/mypage"))
                .andExpect(cookie().exists("SESSION"))
                .andReturn();
        Cookie webviewSession = webviewSessionResult.getResponse().getCookie("SESSION");

        mockMvc.perform(get("/api/users/me").cookie(webviewSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.nickname").value("모바일사용자"));

        mockMvc.perform(post("/api/mobile/auth/session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(java.util.Map.of(
                                "code", code,
                                "state", state,
                                "codeVerifier", verifier))))
                .andExpect(status().isUnauthorized());

        MvcResult webCsrfResult = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie webSession = webCsrfResult.getResponse().getCookie("SESSION");
        CsrfTokenResponse webCsrf = objectMapper.readValue(
                webCsrfResult.getResponse().getContentAsByteArray(),
                CsrfTokenResponse.class);
        mockMvc.perform(post("/api/auth/logout")
                        .cookie(webSession)
                        .header(webCsrf.headerName(), webCsrf.token()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/me").header("X-Auth-Token", mobileSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.nickname").value("모바일사용자"));

        MvcResult mobileCsrfResult = mockMvc.perform(get("/api/auth/csrf")
                        .header("X-Auth-Token", mobileSession))
                .andExpect(status().isOk())
                .andReturn();
        CsrfTokenResponse mobileCsrf = objectMapper.readValue(
                mobileCsrfResult.getResponse().getContentAsByteArray(),
                CsrfTokenResponse.class);
        mockMvc.perform(post("/api/auth/logout")
                        .header("X-Auth-Token", mobileSession)
                        .header(mobileCsrf.headerName(), mobileCsrf.token()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/me").header("X-Auth-Token", mobileSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false));
    }
}
