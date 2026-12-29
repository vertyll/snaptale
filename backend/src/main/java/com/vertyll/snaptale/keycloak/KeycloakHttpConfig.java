package com.vertyll.snaptale.keycloak;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;

/**
 * How SnapTale reaches Keycloak over HTTP: its account API, its token endpoint and its signing keys alike. A Keycloak
 * that stops answering fails the call after the timeouts of {@code spring.http.clients} instead of holding the
 * request's thread.
 */
@Configuration(proxyBeanMethods = false)
class KeycloakHttpConfig {

    @Bean
    ClientHttpRequestFactory keycloakRequests(
        ClientHttpRequestFactoryBuilder<?> requestFactories,
        HttpClientSettings httpClients
    ) {
        return requestFactories.build(httpClients);
    }
}
