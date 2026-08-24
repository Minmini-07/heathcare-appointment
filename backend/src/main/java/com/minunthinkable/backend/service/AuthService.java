package com.minunthinkable.backend.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.config.JwtService;
import com.minunthinkable.backend.dto.LoginResponse;
import com.minunthinkable.backend.dto.UserResponse;
import com.minunthinkable.backend.entity.User;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserService userService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(String email, String password) {

        User user;

        try {
            user = userService.getUserByEmail(email);
        } catch (Exception exception) {
            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        if (!user.isActive()) {
            throw new BadCredentialsException(
                    "User account is inactive"
            );
        }

        if (!passwordEncoder.matches(
                password,
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                new UserResponse(user)
        );
    }
}