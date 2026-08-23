package com.sms.dao;

import com.sms.db.DBConnection;
import com.sms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * JDBC access for user accounts.
 */
public class UserDAO {

    private static final String INSERT_SQL =
            "INSERT INTO users (username, full_name, password_hash, salt) VALUES (?, ?, ?, ?)";

    private static final String SELECT_CREDENTIALS_SQL =
            "SELECT id, username, full_name, password_hash, salt FROM users WHERE username = ?";

    public User insert(String username, String fullName, String passwordHash, String salt) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, fullName);
            statement.setString(3, passwordHash);
            statement.setString(4, salt);
            statement.executeUpdate();

            User user = new User();
            user.setUsername(username);
            user.setFullName(fullName);
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
            return user;
        }
    }

    public Optional<StoredUser> findByUsername(String username) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_CREDENTIALS_SQL)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                StoredUser stored = new StoredUser();
                stored.setUser(new User(
                        resultSet.getInt("id"),
                        resultSet.getString("username"),
                        resultSet.getString("full_name")
                ));
                stored.setPasswordHash(resultSet.getString("password_hash"));
                stored.setSalt(resultSet.getString("salt"));
                return Optional.of(stored);
            }
        }
    }

    /**
     * Internal credential record. Hash and salt stay in the DAO layer.
     */
    public static class StoredUser {
        private User user;
        private String passwordHash;
        private String salt;

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public void setPasswordHash(String passwordHash) {
            this.passwordHash = passwordHash;
        }

        public String getSalt() {
            return salt;
        }

        public void setSalt(String salt) {
            this.salt = salt;
        }
    }
}
