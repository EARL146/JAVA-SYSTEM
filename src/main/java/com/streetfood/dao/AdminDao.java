package com.streetfood.dao;

import com.streetfood.util.Database;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDao {

    public boolean authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        String sql = "SELECT password_hash FROM admins WHERE username = ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, username.trim());
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("password_hash");
                    return BCrypt.checkpw(password, hash);
                }
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during authentication: " + e.getMessage(), e);
        }
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        if (!authenticate(username, currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters long.");
        }

        String sql = "UPDATE admins SET password_hash = ? WHERE username = ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
            s.setString(1, newHash);
            s.setString(2, username);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating password: " + e.getMessage(), e);
        }
    }
}
