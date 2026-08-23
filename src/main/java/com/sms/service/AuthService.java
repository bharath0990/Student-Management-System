package com.sms.service;

import com.sms.dao.UserDAO;
import com.sms.model.User;
import com.sms.security.PasswordHasher;

import java.sql.SQLException;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Registration and login rules for application users.
 */
public class AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._]{4,30}$");

    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String fullName, String username, String password, String confirmPassword) throws SQLException {
        requireText(fullName, "Full name");
        requireText(username, "Username");
        requireText(password, "Password");

        String trimmedName = fullName.trim();
        String trimmedUsername = username.trim();

        if (trimmedName.length() < 3) {
            throw new IllegalArgumentException("Full name must be at least 3 characters.");
        }
        if (!USERNAME_PATTERN.matcher(trimmedUsername).matches()) {
            throw new IllegalArgumentException("Username must be 4-30 letters, numbers, dots, or underscores.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Password and confirm password do not match.");
        }
        if (userDAO.findByUsername(trimmedUsername).isPresent()) {
            throw new IllegalArgumentException("That username is already taken.");
        }

        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(password, salt);
        return userDAO.insert(trimmedUsername, trimmedName, hash, salt);
    }

    public User login(String username, String password) throws SQLException {
        requireText(username, "Username");
        requireText(password, "Password");

        Optional<UserDAO.StoredUser> stored = userDAO.findByUsername(username.trim());
        if (stored.isEmpty()) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        UserDAO.StoredUser credentials = stored.get();
        if (!PasswordHasher.matches(password, credentials.getSalt(), credentials.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return credentials.getUser();
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }
}
