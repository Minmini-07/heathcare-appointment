package com.minunthinkable.backend.config;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.UserService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserService userService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserService userService
    ) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        System.out.println(
                "JWT FILTER -> "
                        + request.getMethod()
                        + " "
                        + request.getRequestURI()
        );

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            System.out.println(
                    "JWT FILTER -> No Bearer token"
            );

            filterChain.doFilter(request, response);
            return;
        }

        String token =
                authorizationHeader.substring(7);

        try {

            boolean valid =
                    jwtService.isTokenValid(token);

            System.out.println(
                    "JWT FILTER -> Token valid: "
                            + valid
            );

            if (valid) {

                UUID userId =
                        jwtService.extractUserId(token);

                System.out.println(
                        "JWT FILTER -> User ID: "
                                + userId
                );

                User user =
                        userService.getUserById(userId);

                System.out.println(
                        "JWT FILTER -> User: "
                                + user.getEmail()
                );

                System.out.println(
                        "JWT FILTER -> Active: "
                                + user.isActive()
                );

                System.out.println(
                        "JWT FILTER -> Role: "
                                + user.getRole()
                );

                if (user.isActive()) {

                    UsernamePasswordAuthenticationToken
                            authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    List.of(
                                            new SimpleGrantedAuthority(
                                                    "ROLE_"
                                                            + user.getRole().name()
                                            )
                                    )
                            );

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(
                                    authentication
                            );

                    System.out.println(
                            "JWT FILTER -> Authentication SET"
                    );
                }
            }

        } catch (Exception exception) {

            System.out.println(
                    "JWT FILTER -> AUTHENTICATION ERROR"
            );

            exception.printStackTrace();
        }

        filterChain.doFilter(
                request,
                response
        );
    }
}