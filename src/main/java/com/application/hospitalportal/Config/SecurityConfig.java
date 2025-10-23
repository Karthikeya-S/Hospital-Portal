package com.application.hospitalportal.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())  // disable CSRF for simplicity
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/patient/register", "/doctor/register",
                                "/patient/login", "/doctor/login",
                                "/css/**").permitAll()  // public pages
                        .anyRequest().permitAll()  // allow everything else for now
                )
                .formLogin(form -> form.disable())  // disable default login form
                .httpBasic(httpBasic -> httpBasic.disable());  // disable basic auth
        return http.build();
    }
}