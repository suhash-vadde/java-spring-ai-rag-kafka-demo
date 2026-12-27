package com.suhash.demo.config;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
@Configuration public class SecurityConfig {
 @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
  return http.csrf(c->c.disable())
   .authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/api/demo/**","/api/analyze/**","/api/report").permitAll().anyRequest().authenticated())
   .oauth2ResourceServer(o->o.jwt(j->{})) // set spring.security.oauth2.resourceserver.jwt.issuer-uri in real env
   .build();
 }
}
