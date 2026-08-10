package com.rest.server.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.client.endpoint.RestClientAuthorizationCodeTokenResponseClient;
import org.springframework.util.LinkedMultiValueMap;

import com.rest.server.domain.auth.security.AppleClientSecretGenerator;

@Configuration(proxyBeanMethods = false)
public class OAuth2ClientConfig {

    @Bean
    public OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> authorizationCodeTokenResponseClient(
            AppleClientSecretGenerator appleClientSecretGenerator) {
        RestClientAuthorizationCodeTokenResponseClient client =
                new RestClientAuthorizationCodeTokenResponseClient();
        client.setParametersConverter(grantRequest -> {
            LinkedMultiValueMap<String, String> parameters = new LinkedMultiValueMap<>();
            if ("apple".equals(grantRequest.getClientRegistration().getRegistrationId())) {
                parameters.set(
                        "client_secret",
                        appleClientSecretGenerator.generate(
                                grantRequest.getClientRegistration().getClientId()));
            }
            return parameters;
        });
        return client;
    }
}
