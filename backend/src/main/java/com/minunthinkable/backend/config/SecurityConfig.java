package com.minunthinkable.backend.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {
                })
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                // =========================
                // Public
                // =========================

                .requestMatchers(
                        "/api/auth/login",
                        "/api/users"
                ).permitAll()

                /*
                 * Google OAuth callback MUST be public.
                 *
                 * Google redirects the browser here directly,
                 * so there is no Authorization: Bearer JWT header.
                 *
                 * The OAuth state parameter identifies the user.
                 */
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/calendar/oauth/callback"
                ).permitAll()

                // =========================
                // Prescription
                // =========================

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/appointments/*/prescription"
                ).hasRole("DOCTOR")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/appointments/*/prescription/doctor"
                ).hasRole("DOCTOR")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/appointments/*/prescription"
                ).hasRole("PATIENT")

                // =========================
                // Admin
                // =========================

                .requestMatchers(
                        "/api/admin/**"
                ).hasRole("ADMIN")

                // =========================
                // Appointments
                // =========================

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/appointments"
                ).hasRole("PATIENT")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/appointments/patient"
                ).hasRole("PATIENT")

                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/appointments/*/reschedule"
                ).hasRole("PATIENT")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/appointments/doctor/**"
                ).hasAnyRole("DOCTOR", "ADMIN")

                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/appointments/*/cancel"
                ).hasRole("PATIENT")

                // =========================
                // Doctor discovery
                // =========================

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/doctors"
                ).hasAnyRole(
                        "PATIENT",
                        "DOCTOR",
                        "ADMIN"
                )

                // =========================
                // Availability
                // =========================

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/doctors/*/availability"
                ).hasAnyRole(
                        "PATIENT",
                        "DOCTOR",
                        "ADMIN"
                )

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/doctors/*/availability"
                ).hasAnyRole(
                        "DOCTOR",
                        "ADMIN"
                )

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/doctors/availability/*"
                ).hasAnyRole(
                        "DOCTOR",
                        "ADMIN"
                )

                // =========================
                // Doctor leave
                // =========================

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/doctors/*/leave"
                ).hasAnyRole(
                        "PATIENT",
                        "DOCTOR",
                        "ADMIN"
                )

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/doctors/*/leave"
                ).hasAnyRole(
                        "DOCTOR",
                        "ADMIN"
                )

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/doctors/*/leave/*"
                ).hasAnyRole(
                        "DOCTOR",
                        "ADMIN"
                )

                // =========================
                // AI Previsit Summary
                // =========================

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/appointments/*/previsit-summary"
                ).hasAnyRole(
                        "PATIENT",
                        "DOCTOR",
                        "ADMIN"
                )

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/appointments/*/previsit-summary"
                ).hasAnyRole(
                        "PATIENT",
                        "DOCTOR",
                        "ADMIN"
                )

                // =========================
                // Everything else
                // =========================

                .anyRequest().authenticated()
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        response.sendError(
                                                401,
                                                "Authentication required"
                                        )
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(
                        "http://localhost:5173"
                )
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of("*")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}
