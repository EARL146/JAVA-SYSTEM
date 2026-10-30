package com.streetfood.dao;

import com.streetfood.model.CartItem;
import com.streetfood.model.Product;
import com.streetfood.util.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDao {

    public void saveOrUpdate(String studentIdentifier, String studentName, long productId, int quantity) {
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) return;

        if (quantity <= 0) {
            removeItem(studentIdentifier, productId);
            return;
        }

        String sql = "INSERT INTO student_cart(student_identifier, student_name, product_id, quantity) " +
                     "VALUES(?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE quantity = ?, student_name = COALESCE(?, student_name), updated_at = CURRENT_TIMESTAMP";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, studentIdentifier.trim());
            s.setString(2, studentName != null && !studentName.isBlank() ? studentName.trim() : null);
            s.setLong(3, productId);
            s.setInt(4, quantity);
            s.setInt(5, quantity);
            s.setString(6, studentName != null && !studentName.isBlank() ? studentName.trim() : null);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving selected product to database: " + e.getMessage(), e);
        }
    }

    public void removeItem(String studentIdentifier, long productId) {
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) return;
        String sql = "DELETE FROM student_cart WHERE student_identifier = ? AND product_id = ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, studentIdentifier.trim());
            s.setLong(2, productId);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error removing item from database: " + e.getMessage(), e);
        }
    }

    public void clearCart(String studentIdentifier) {
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) return;
        String sql = "DELETE FROM student_cart WHERE student_identifier = ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, studentIdentifier.trim());
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error clearing cart from database: " + e.getMessage(), e);
        }
    }

    public List<CartItem> loadCart(String studentIdentifier) {
        List<CartItem> list = new ArrayList<>();
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) return list;

        String sql = "SELECT sc.quantity, p.*, c.name AS category_name " +
                     "FROM student_cart sc " +
                     "JOIN products p ON p.id = sc.product_id " +
                     "JOIN categories c ON c.id = p.category_id " +
                     "WHERE sc.student_identifier = ? " +
                     "ORDER BY sc.created_at ASC";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, studentIdentifier.trim());
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product(
                            rs.getLong("id"),
                            rs.getLong("category_id"),
                            rs.getString("category_name"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getBigDecimal("price"),
                            rs.getInt("stock_quantity"),
                            rs.getInt("low_stock_threshold"),
                            rs.getString("image_path"),
                            rs.getString("status")
                    );
                    int qty = rs.getInt("quantity");
                    list.add(new CartItem(product, qty));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error loading cart from database: " + e.getMessage(), e);
        }
    }

    public String loadStudentName(String studentIdentifier) {
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) return null;
        String sql = "SELECT student_name FROM student_cart WHERE student_identifier = ? AND student_name IS NOT NULL LIMIT 1";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, studentIdentifier.trim());
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("student_name");
                }
            }
            return null;
        } catch (SQLException e) {
            return null;
        }
    }
}
