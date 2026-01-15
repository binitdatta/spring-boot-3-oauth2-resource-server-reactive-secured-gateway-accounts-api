package com.manh.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;
import org.springframework.security.oauth2.server.resource.web.reactive.function.client.ServerBearerExchangeFilterFunction;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
class Config {

//    @Bean
//    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
//        http.authorizeExchange(auth -> auth.pathMatchers("/health").permitAll())
//                .authorizeExchange(auth -> auth.anyExchange().authenticated())
//                .oauth2ResourceServer((oauth2) -> oauth2.jwt(Customizer.withDefaults()));
//        http.csrf(ServerHttpSecurity.CsrfSpec::disable);
//        return http.build();
//    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(
            ServerHttpSecurity http,
            MultiTenantReactiveJwtAuthenticationManagerResolver multiTenantResolver) {

        http.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/health").permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationManagerResolver(multiTenantResolver)
                );

        return http.build();
    }

    @Bean
    WebClient webClient() {
        return WebClient.builder()
                .filter(new ServerBearerExchangeFilterFunction())
                .baseUrl("http://localhost:8083")
                .build();
    }

//    @Bean
//    public MultiTenantReactiveJwtAuthenticationManagerResolver multiTenantResolver() {
//        Map<String, ReactiveJwtDecoder> jwtDecoders = Map.of(
//                "http://0.0.0.0:8080/realms/multitannt-realm-1",
//                ReactiveJwtDecoders.fromIssuerLocation("http://0.0.0.0:8080/realms/multitannt-realm-1"),
//
//                "http://0.0.0.0:8080/realms/multitannt-realm-2",
//                ReactiveJwtDecoders.fromIssuerLocation("http://0.0.0.0:8080/realms/multitannt-realm-2")
//        );
//
//        return new MultiTenantReactiveJwtAuthenticationManagerResolver(jwtDecoders);
//    }

    @Bean
    public MultiTenantReactiveJwtAuthenticationManagerResolver multiTenantResolver(MultiTenantIssuerProperties properties) {
        Map<String, ReactiveJwtDecoder> jwtDecoders = properties.getIssuers().stream()
                .collect(Collectors.toMap(
                        issuer -> issuer,
                        ReactiveJwtDecoders::fromIssuerLocation
                ));

        return new MultiTenantReactiveJwtAuthenticationManagerResolver(jwtDecoders);
    }
}
