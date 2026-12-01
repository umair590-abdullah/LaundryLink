package com.laundrylink.bl.controller;

import com.laundrylink.bl.model.User;

/** Carries a simple login outcome from the business layer to JavaFX. */
public record AuthResult(boolean success, String message, User user) {
    public static AuthResult success(User user) { return new AuthResult(true, "Welcome, " + user.getName() + ".", user); }
    public static AuthResult failure(String message) { return new AuthResult(false, message, null); }
}
