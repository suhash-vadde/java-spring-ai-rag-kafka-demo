package com.suhash.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Demo security setup: actuator health and the demo APIs are open locally.
 * Lock this down (OAuth2/JWT) before any real deployment.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/api/rag/**", "/api/analyze/**", "/api/report", "/api/demo/**").permitAll()
                        .anyRequest().authenticated())
                .build();
    }
}
