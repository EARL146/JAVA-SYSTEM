package com.streetfood.dao;

import com.streetfood.model.AuditLog;
import com.streetfood.util.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditDao {

    public void logAction(String actionType, Long productId, String productName, String details, String adminUsername) {
        String sql = "INSERT INTO product_audit_log(action_type, product_id, product_name, details, admin_username) " +
                     "VALUES(?, ?, ?, ?, ?)";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, actionType);
            if (productId != null) s.setLong(2, productId); else s.setNull(2, Types.BIGINT);
            s.setString(3, productName != null ? productName : "Product");
            s.setString(4, details != null ? details : "");
            s.setString(5, adminUsername != null ? adminUsername : "Admin");
            s.executeUpdate();
        } catch (SQLException e) {
            // Log to console if audit write fails, do not block main transaction
            System.err.println("Could not record audit log: " + e.getMessage());
        }
    }

    public void logAction(String actionType, String adminUsername, String details) {
        logAction(actionType, null, "Student Profile", details, adminUsername);
    }

    public List<AuditLog> getRecentLogs(int limit) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM product_audit_log ORDER BY created_at DESC LIMIT ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, limit > 0 ? limit : 50);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error loading audit logs: " + e.getMessage(), e);
        }
    }

    private AuditLog map(ResultSet rs) throws SQLException {
        Long pid = rs.getLong("product_id");
        if (rs.wasNull()) pid = null;

        return new AuditLog(
                rs.getLong("id"),
                rs.getString("action_type"),
                pid,
                rs.getString("product_name"),
                rs.getString("details"),
                rs.getString("admin_username"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
