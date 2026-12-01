package com.laundrylink.bl.controller;

import com.laundrylink.bl.model.User;
import com.laundrylink.bl.util.PasswordHasher;
import com.laundrylink.db.dao.AdminDAO;
import com.laundrylink.db.dao.CustomerDAO;
import com.laundrylink.db.dao.StaffDAO;
import com.laundrylink.db.dao.UserRepository;
import java.util.List;
import java.util.Optional;

/** GRASP Controller: handles login requests from the JavaFX screen. */
public class AuthController {
    private final List<UserRepository<? extends User>> repositories;

    public AuthController() {
        repositories = List.of(new CustomerDAO(), new StaffDAO(), new AdminDAO());
    }

    public AuthResult login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return AuthResult.failure("Enter your email and password.");
        }
        for (UserRepository<? extends User> repository : repositories) {
            Optional<? extends User> found = repository.findByEmail(email.trim());
            if (found.isPresent()) {
                User user = found.get();
                if (!PasswordHasher.matches(password, user.getPasswordHash(), user.getPasswordSalt())) {
                    return AuthResult.failure("Email or password is incorrect.");
                }
                if (!user.isAllowedToLogin()) return AuthResult.failure(user.getLoginBlockedMessage());
                user.login();
                AppSession.getInstance().setCurrentUser(user);
                return AuthResult.success(user);
            }
        }
        return AuthResult.failure("Email or password is incorrect.");
    }

    public void logout() { AppSession.getInstance().clear(); }
}
