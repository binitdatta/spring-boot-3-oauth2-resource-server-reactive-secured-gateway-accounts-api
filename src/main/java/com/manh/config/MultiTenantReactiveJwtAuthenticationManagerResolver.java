package com.manh.config;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.ReactiveAuthenticationManagerResolver;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtReactiveAuthenticationManager;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;

public class MultiTenantReactiveJwtAuthenticationManagerResolver implements ReactiveAuthenticationManagerResolver<ServerWebExchange> {

    private final Map<String, ReactiveJwtDecoder> jwtDecoders;

    public MultiTenantReactiveJwtAuthenticationManagerResolver(Map<String, ReactiveJwtDecoder> jwtDecoders) {
        this.jwtDecoders = jwtDecoders;
    }

    @Override
    public Mono<ReactiveAuthenticationManager> resolve(ServerWebExchange exchange) {
        return Mono.justOrEmpty(resolveToken(exchange))
                .flatMap(token -> {
                    try {
                        JWT jwt = JWTParser.parse(token);
                        String issuer = jwt.getJWTClaimsSet().getIssuer();
                        ReactiveJwtDecoder decoder = jwtDecoders.get(issuer);
                        if (decoder == null) {
                            return Mono.error(new BadCredentialsException("Unknown issuer: " + issuer));
                        }

                        JwtReactiveAuthenticationManager manager = new JwtReactiveAuthenticationManager(decoder);
                        JwtAuthenticationConverter delegate = new JwtAuthenticationConverter();

//                        manager.setJwtAuthenticationConverter(new JwtAuthenticationConverter());
                        manager.setJwtAuthenticationConverter(new ReactiveJwtAuthenticationConverterAdapter(delegate));


                        return Mono.just(manager);

                    } catch (Exception e) {
                        return Mono.error(new BadCredentialsException("Invalid token", e));
                    }
                });
    }

    private String resolveToken(ServerWebExchange exchange) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
