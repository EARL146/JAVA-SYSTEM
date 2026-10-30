package com.streetfood.dao;

import com.streetfood.model.Category;
import com.streetfood.model.Product;
import com.streetfood.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CatalogDao {

    private final AuditDao auditDao = new AuditDao();

    public List<Category> categories(boolean activeOnly) {
        String query = "SELECT * FROM categories" + (activeOnly ? " WHERE status='ACTIVE'" : "") + " ORDER BY name";
        List<Category> list = new ArrayList<>();
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(query);
             ResultSet rs = s.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("status")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching categories: " + e.getMessage(), e);
        }
    }

    public void saveCategory(long id, String name, String description, String status) {
        String sql = (id == 0)
                ? "INSERT INTO categories(name, description, status) VALUES(?, ?, ?)"
                : "UPDATE categories SET name=?, description=?, status=? WHERE id=?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, name);
            s.setString(2, description);
            s.setString(3, status);
            if (id != 0) {
                s.setLong(4, id);
            }
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving category: " + e.getMessage(), e);
        }
    }

    public void deleteCategory(long id) {
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement("DELETE FROM categories WHERE id=?")) {
            s.setLong(1, id);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete this category because products are assigned to it.", e);
        }
    }

    public List<Product> products(String search, Long categoryId, boolean activeOnly) {
        StringBuilder query = new StringBuilder(
                "SELECT p.*, c.name AS category_name FROM products p " +
                "JOIN categories c ON c.id = p.category_id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (activeOnly) {
            query.append(" AND p.status = 'ACTIVE'");
        }
        if (search != null && !search.isBlank()) {
            query.append(" AND (p.name LIKE ? OR p.description LIKE ?)");
            String term = "%" + search.trim() + "%";
            params.add(term);
            params.add(term);
        }
        if (categoryId != null && categoryId > 0) {
            query.append(" AND p.category_id = ?");
            params.add(categoryId);
        }
        query.append(" ORDER BY c.name, p.name");

        return readProducts(query.toString(), params);
    }

    public Product product(long id, Connection c) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name FROM products p " +
                     "JOIN categories c ON c.id = p.category_id WHERE p.id = ?";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setLong(1, id);
            try (ResultSet rs = s.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private List<Product> readProducts(String sql, List<Object> params) {
        List<Product> list = new ArrayList<>();
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                s.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error reading products: " + e.getMessage(), e);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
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
    }

    public void saveProduct(long id, long categoryId, String name, String desc,
                            BigDecimal price, int stock, int threshold, String image, String status) {
        saveProduct(id, categoryId, name, desc, price, stock, threshold, image, status, "Admin");
    }

    public void saveProduct(long id, long categoryId, String name, String desc,
                            BigDecimal price, int stock, int threshold, String image, String status, String adminUser) {
        String sql = (id == 0)
                ? "INSERT INTO products(category_id, name, description, price, stock_quantity, low_stock_threshold, image_path, status) VALUES(?,?,?,?,?,?,?,?)"
                : "UPDATE products SET category_id=?, name=?, description=?, price=?, stock_quantity=?, low_stock_threshold=?, image_path=?, status=? WHERE id=?";

        // If editing, check previous product to determine changes
        Product oldProd = null;
        if (id != 0) {
            try (Connection c = Database.connection()) {
                oldProd = product(id, c);
            } catch (SQLException ignored) {}
        }

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setLong(1, categoryId);
            s.setString(2, name);
            s.setString(3, desc);
            s.setBigDecimal(4, price);
            s.setInt(5, stock);
            s.setInt(6, threshold);
            s.setString(7, image);
            s.setString(8, status);
            if (id != 0) {
                s.setLong(9, id);
            }
            s.executeUpdate();

            // Record into product_audit_log in database
            if (id == 0) {
                long newId = 0;
                try (ResultSet rs = s.getGeneratedKeys()) {
                    if (rs.next()) newId = rs.getLong(1);
                }
                auditDao.logAction("PRODUCT_ADDED", newId, name,
                        "New item added: '" + name + "' at ₱" + price + " (Initial stock: " + stock + ")",
                        adminUser != null ? adminUser : "Admin");
            } else {
                StringBuilder changes = new StringBuilder("Updated: ");
                if (oldProd != null) {
                    if (oldProd.price().compareTo(price) != 0) {
                        changes.append("Price changed from ₱").append(oldProd.price()).append(" to ₱").append(price).append(". ");
                    }
                    if (oldProd.stockQuantity() != stock) {
                        changes.append("Stock adjusted from ").append(oldProd.stockQuantity()).append(" to ").append(stock).append(". ");
                    }
                    if (!oldProd.status().equalsIgnoreCase(status)) {
                        changes.append("Status changed to ").append(status).append(". ");
                    }
                }
                if (changes.length() == 9) {
                    changes.append("Details and configuration modified for '").append(name).append("'.");
                }
                auditDao.logAction("PRODUCT_UPDATED", id, name, changes.toString(), adminUser != null ? adminUser : "Admin");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error saving product: " + e.getMessage(), e);
        }
    }

    public void deleteProduct(long id) {
        deleteProduct(id, "Admin");
    }

    public void deleteProduct(long id, String adminUser) {
        String pName = "Product #" + id;
        try (Connection c = Database.connection()) {
            Product p = product(id, c);
            if (p != null) pName = p.name();
        } catch (SQLException ignored) {}

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement("DELETE FROM products WHERE id=?")) {
            s.setLong(1, id);
            s.executeUpdate();

            // Record into product_audit_log
            auditDao.logAction("PRODUCT_DELETED", id, pName,
                    "Admin removed product '" + pName + "' from the active menu.",
                    adminUser != null ? adminUser : "Admin");
        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete this product because it has associated orders.", e);
        }
    }

    public void restock(long id, int additionalUnits) {
        restock(id, additionalUnits, "Admin");
    }

    public void restock(long id, int additionalUnits, String adminUser) {
        if (additionalUnits <= 0) {
            throw new IllegalArgumentException("Restock quantity must be greater than zero.");
        }

        String pName = "Product #" + id;
        int newStock = 0;
        try (Connection c = Database.connection()) {
            Product p = product(id, c);
            if (p != null) {
                pName = p.name();
                newStock = p.stockQuantity() + additionalUnits;
            }
        } catch (SQLException ignored) {}

        String sql = "UPDATE products SET stock_quantity = stock_quantity + ? WHERE id = ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, additionalUnits);
            s.setLong(2, id);
            s.executeUpdate();

            // Record into product_audit_log
            auditDao.logAction("STOCK_RESTOCKED", id, pName,
                    "Restocked +" + additionalUnits + " units (Available stock is now " + newStock + ")",
                    adminUser != null ? adminUser : "Admin");
        } catch (SQLException e) {
            throw new RuntimeException("Error restocking product: " + e.getMessage(), e);
        }
    }
}
