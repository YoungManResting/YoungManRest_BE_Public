package com.rest.server.global.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.rest.server.domain.auth.security.ApplicationAuthorizationRequestResolver;
import com.rest.server.domain.auth.security.ApplicationOAuth2UserService;
import com.rest.server.domain.auth.security.ApplicationOidcUserService;
import com.rest.server.domain.auth.security.OAuthLoginSuccessHandler;
import com.rest.server.domain.auth.security.OAuthLoginFailureHandler;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final ApplicationAuthorizationRequestResolver authorizationRequestResolver;
    private final ApplicationOAuth2UserService oAuth2UserService;
    private final ApplicationOidcUserService oidcUserService;
    private final OAuthLoginSuccessHandler loginSuccessHandler;
    private final OAuthLoginFailureHandler loginFailureHandler;
    private final OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> tokenResponseClient;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> {})
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/api/auth/oauth2/callback/apple",
                        "/api/mobile/auth/session",
                        "/api/internal/collaboration/**"))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .sessionFixation(sessionFixation -> sessionFixation.changeSessionId()))
                .requestCache(requestCache -> requestCache.requestCache(new NullRequestCache()))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/what-is/articles",
                                "/api/what-is/articles/*",
                                "/api/what-is/articles/*/alternates",
                                "/api/what-is/locales",
                                "/api/what-is/locales/*/articles",
                                "/api/what-is/locales/*/articles/*",
                                "/api/vibe-coach/audiences",
                                "/api/vibe-coach/audiences/*/problems",
                                "/api/vibe-coach/audiences/*/problems/*",
                                "/api/ai-competency/community",
                                "/api/study-groups/public")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/ai-competency/chat/messages",
                                "/api/ai-competency/games/*/clear-events",
                                "/api/vibe-coach/messages").permitAll()
                        .requestMatchers(
                                "/api/auth/csrf",
                                "/api/users/me",
                                "/api/mobile/auth/oauth2/authorization/**",
                                "/api/mobile/auth/session",
                                "/api/internal/collaboration/**",
                                "/oauth2/authorization/**",
                                "/api/auth/oauth2/callback/**",
                                "/api/community/boards",
                                "/api/forms/**",
                                "/livez",
                                "/actuator/health/liveness",
                                "/actuator/prometheus",
                                "/swagger-ui/**",
                                "/v3/api-docs/**")
                        .permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/community/posts",
                                "/api/community/posts/popular",
                                "/api/community/posts/*",
                                "/api/community/posts/*/comments")
                        .permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(endpoint -> endpoint
                                .authorizationRequestResolver(authorizationRequestResolver))
                        .redirectionEndpoint(endpoint -> endpoint
                                .baseUri("/api/auth/oauth2/callback/*"))
                        .tokenEndpoint(endpoint -> endpoint
                                .accessTokenResponseClient(tokenResponseClient))
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(oAuth2UserService)
                                .oidcUserService(oidcUserService))
                        .successHandler(loginSuccessHandler)
                        .failureHandler(loginFailureHandler))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_NO_CONTENT))
                        .permitAll())
                .formLogin(formLogin -> formLogin.disable())
                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration appleCallbackConfiguration = new CorsConfiguration();
        appleCallbackConfiguration.setAllowedOrigins(List.of("https://appleid.apple.com"));
        appleCallbackConfiguration.setAllowedMethods(List.of("POST"));
        appleCallbackConfiguration.setAllowedHeaders(List.of("Content-Type"));
        appleCallbackConfiguration.setAllowCredentials(true);

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(frontendUrl));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "X-CSRF-TOKEN"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/auth/oauth2/callback/apple", appleCallbackConfiguration);
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
