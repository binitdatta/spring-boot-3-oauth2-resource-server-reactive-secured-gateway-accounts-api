package com.manh.controller;

import com.manh.model.Account;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.Random;

@RestController
public class AccountserviceApplication {

//    @GetMapping(value = "/accounts")
//    public Account generateRandom() {
//        SecurityContext context = SecurityContextHolder.getContext();
//        Authentication authentication = context.getAuthentication();
//        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
//        System.out.println(authorities);
//        return new Account( "" + new Random().nextInt(100), "test");
//    }

    @GetMapping(value = "/accounts")
    public Mono<Account> generateRandom() {
        return ReactiveSecurityContextHolder.getContext()
                .map(securityContext -> {
                    Authentication authentication = securityContext.getAuthentication();
                    Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
                    System.out.println("Authorities: " + authorities);
                    return new Account("" + new Random().nextInt(100), "test");
                });
    }

    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("UP");
    }
}

