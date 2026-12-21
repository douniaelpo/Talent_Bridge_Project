package com.talentbridge.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // API REST (/talentbridge/**) : JWT, sans session
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/talentbridge/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/talentbridge/**").permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // pages Thymeleaf : login classique avec session
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/offres/*/postuler").hasRole("CANDIDATE")
                        .requestMatchers("/", "/login", "/inscription", "/offres", "/offres/**",
                                "/css/**", "/js/**", "/images/**", "/erreur").permitAll()
                        .requestMatchers("/candidat/**").hasRole("CANDIDATE")
                        .requestMatchers("/evaluateur/**").hasRole("EVALUATOR")
                        .requestMatchers("/disponibilites/**").hasAnyRole("CANDIDATE", "EVALUATOR")
                        .requestMatchers("/recruteur/**").hasAnyRole("RECRUITER", "COMPANY_MANAGER", "PLATFORM_ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/accueil", true)
                        .failureUrl("/login?erreur")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?deconnecte")
                        .permitAll()
                );

        return http.build();
    }
}
