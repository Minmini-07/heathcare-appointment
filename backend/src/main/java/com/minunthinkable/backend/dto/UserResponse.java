package com.minunthinkable.backend.dto;

import java.util.UUID;

import com.minunthinkable.backend.entity.User;

public class UserResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private User.Role role;
    private boolean active;

    public UserResponse() {
    }

    public UserResponse(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.role = user.getRole();
        this.active = user.isActive();
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public User.Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }
}