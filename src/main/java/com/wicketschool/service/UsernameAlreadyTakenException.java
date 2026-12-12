package com.wicketschool.service;

/** Thrown when somebody tries to register a username that already exists (ignoring case). */
public class UsernameAlreadyTakenException extends RuntimeException {

    private final String username;

    public UsernameAlreadyTakenException(String username) {
        super("Username already taken: " + username);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
