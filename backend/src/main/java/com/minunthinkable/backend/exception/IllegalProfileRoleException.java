package com.minunthinkable.backend.exception;

public class IllegalProfileRoleException extends RuntimeException {

    public IllegalProfileRoleException(String message) {
        super(message);
    }
}