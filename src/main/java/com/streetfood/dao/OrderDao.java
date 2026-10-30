package com.streetfood.dao;

import com.streetfood.exception.ValidationException;
import com.streetfood.model.CartItem;
import com.streetfood.model.Order;
import com.streetfood.model.OrderItem;
import com.streetfood.model.OrderStatus;
import com.streetfood.model.Product;
import com.streetfood.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public long checkout(String studentName, String studentIdentifier, List<CartItem> cart) {
        if (cart == null || cart.isEmpty()) {
            throw new ValidationException("Cart is empty. Please add items before checkout.");
        }

        try (Connection c = Database.connection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                List<Product> freshProducts = new ArrayList<>();
                StringBuilder summaryBuilder = new StringBuilder();

                // Verify availability and calculate total
                for (int idx = 0; idx < cart.size(); idx++) {
                    CartItem item = cart.get(idx);
                    Product p = new CatalogDao().product(item.product.id(), c);
                    if (p == null || !p.available()) {
                        throw new ValidationException("Product '" + item.product.name() + "' is no longer available.");
                    }
                    if (item.quantity() > p.stockQuantity()) {
                        throw new ValidationException("Only " + p.stockQuantity() + " units available for '" + p.name() + "'.");
                    }
                    freshProducts.add(p);
                    total = total.add(p.price().multiply(BigDecimal.valueOf(item.quantity())));

                    summaryBuilder.append(p.name()).append(" x").append(item.quantity());
                    if (idx < cart.size() - 1) {
                        summaryBuilder.append(", ");
                    }
                }
                String itemsSummary = summaryBuilder.toString();

                // Create Order record with items_summary directly in orders table
                long orderId;
                String orderSql = "INSERT INTO orders(student_name, student_identifier, items_summary, total_amount, order_status) VALUES(?,?,?,?, 'PENDING')";
                try (PreparedStatement s = c.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    s.setString(1, studentName);
                    s.setString(2, studentIdentifier);
                    s.setString(3, itemsSummary);
                    s.setBigDecimal(4, total);
                    s.executeUpdate();
                    try (ResultSet k = s.getGeneratedKeys()) {
                        if (!k.next()) {
                            throw new SQLException("Failed to retrieve generated order ID.");
                        }
                        orderId = k.getLong(1);
                    }
                }

                // Insert Items & Atomic Stock Reduction
                String itemSql = "INSERT INTO order_items(order_id, product_id, product_name, quantity, price, subtotal) VALUES(?,?,?,?,?,?)";
                String stockSql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE id = ? AND stock_quantity >= ?";

                for (int i = 0; i < cart.size(); i++) {
                    CartItem ci = cart.get(i);
                    Product p = freshProducts.get(i);
                    BigDecimal itemSubtotal = p.price().multiply(BigDecimal.valueOf(ci.quantity()));

                    try (PreparedStatement itStmt = c.prepareStatement(itemSql);
                         PreparedStatement stockStmt = c.prepareStatement(stockSql)) {

                        itStmt.setLong(1, orderId);
                        itStmt.setLong(2, p.id());
                        itStmt.setString(3, p.name());
                        itStmt.setInt(4, ci.quantity());
                        itStmt.setBigDecimal(5, p.price());
                        itStmt.setBigDecimal(6, itemSubtotal);
                        itStmt.executeUpdate();

                        // Atomic stock decrement
                        stockStmt.setInt(1, ci.quantity());
                        stockStmt.setLong(2, p.id());
                        stockStmt.setInt(3, ci.quantity());
                        int updated = stockStmt.executeUpdate();
                        if (updated == 0) {
                            throw new ValidationException("Stock ran out for '" + p.name() + "' while placing the order.");
                        }

                        notifyStock(c, p, ci.quantity());
                    }
                }

                // Clear persistent student cart from database upon successful order
                try (PreparedStatement clearCartStmt = c.prepareStatement("DELETE FROM student_cart WHERE student_identifier=?")) {
                    clearCartStmt.setString(1, studentIdentifier);
                    clearCartStmt.executeUpdate();
                }

                // Send New Order Notification to Admin
                notify(c, "NEW_ORDER", "New Order #" + orderId,
                        "Order placed by " + studentName + " (" + studentIdentifier + ") totaling ₱" + total,
                        null, orderId);

                c.commit();
                return orderId;
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during checkout: " + e.getMessage(), e);
        }
    }

    private void notifyStock(Connection c, Product p, int orderedQuantity) throws SQLException {
        int remaining = p.stockQuantity() - orderedQuantity;
        if (remaining == 0) {
            notifyOnce(c, "OUT_OF_STOCK", "Out of Stock: " + p.name(),
                    p.name() + " has reached 0 units and is now marked out of stock.", p.id());
        } else if (remaining <= p.lowStockThreshold()) {
            notifyOnce(c, "LOW_STOCK", "Low Stock Alert: " + p.name(),
                    p.name() + " is down to " + remaining + " units (threshold: " + p.lowStockThreshold() + "). Restock soon.", p.id());
        }
    }

    private void notifyOnce(Connection c, String type, String title, String message, long productId) throws SQLException {
        String checkSql = "SELECT id FROM notifications WHERE type=? AND related_product_id=? AND created_at > DATE_SUB(NOW(), INTERVAL 1 DAY) LIMIT 1";
        try (PreparedStatement q = c.prepareStatement(checkSql)) {
            q.setString(1, type);
            q.setLong(2, productId);
            try (ResultSet r = q.executeQuery()) {
                if (r.next()) {
                    return; // Already notified within the past 24 hours
                }
            }
        }
        notify(c, type, title, message, productId, null);
    }

    private void notify(Connection c, String type, String title, String message, Long productId, Long orderId) throws SQLException {
        String sql = "INSERT INTO notifications(type, title, message, related_product_id, related_order_id) VALUES(?,?,?,?,?)";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, type);
            s.setString(2, title);
            s.setString(3, message);
            if (productId == null) s.setNull(4, Types.BIGINT); else s.setLong(4, productId);
            if (orderId == null) s.setNull(5, Types.BIGINT); else s.setLong(5, orderId);
            s.executeUpdate();
        }
    }

    public List<Order> orders(String studentId) {
        String sql = "SELECT * FROM orders" +
                     (studentId != null && !studentId.isBlank() ? " WHERE student_identifier=? " : " ") +
                     "ORDER BY created_at DESC";
        List<Order> list = new ArrayList<>();
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            if (studentId != null && !studentId.isBlank()) {
                s.setString(1, studentId.trim());
            }
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    list.add(mapOrder(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching orders: " + e.getMessage(), e);
        }
    }

    public List<OrderItem> items(long orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> list = new ArrayList<>();
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setLong(1, orderId);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(
                            rs.getLong("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("price"),
                            rs.getBigDecimal("subtotal")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching order items: " + e.getMessage(), e);
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getLong("id"),
                rs.getString("student_name"),
                rs.getString("student_identifier"),
                rs.getString("items_summary"),
                rs.getBigDecimal("total_amount"),
                OrderStatus.valueOf(rs.getString("order_status")),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }

    public void updateStatus(long orderId, OrderStatus nextStatus) {
        try (Connection c = Database.connection()) {
            c.setAutoCommit(false);
            try {
                Order oldOrder;
                String lockSql = "SELECT * FROM orders WHERE id=? FOR UPDATE";
                try (PreparedStatement s = c.prepareStatement(lockSql)) {
                    s.setLong(1, orderId);
                    try (ResultSet r = s.executeQuery()) {
                        if (!r.next()) {
                            throw new ValidationException("Order #" + orderId + " not found.");
                        }
                        oldOrder = mapOrder(r);
                    }
                }

                if (oldOrder.status() == nextStatus) {
                    return;
                }

                // If cancelling, restore inventory if not restored yet
                if (nextStatus == OrderStatus.CANCELLED && oldOrder.status() != OrderStatus.CANCELLED) {
                    String selectItemsSql = "SELECT product_id, quantity FROM order_items WHERE order_id=?";
                    String restoreSql = "UPDATE products SET stock_quantity = stock_quantity + ? WHERE id=?";

                    try (PreparedStatement itemsStmt = c.prepareStatement(selectItemsSql);
                         PreparedStatement restoreStmt = c.prepareStatement(restoreSql)) {
                        itemsStmt.setLong(1, orderId);
                        try (ResultSet r = itemsStmt.executeQuery()) {
                            while (r.next()) {
                                restoreStmt.setInt(1, r.getInt("quantity"));
                                restoreStmt.setLong(2, r.getLong("product_id"));
                                restoreStmt.addBatch();
                            }
                        }
                        restoreStmt.executeBatch();
                    }

                    try (PreparedStatement s = c.prepareStatement("UPDATE orders SET stock_restored=TRUE WHERE id=?")) {
                        s.setLong(1, orderId);
                        s.executeUpdate();
                    }
                }

                // Update status
                try (PreparedStatement s = c.prepareStatement("UPDATE orders SET order_status=? WHERE id=?")) {
                    s.setString(1, nextStatus.name());
                    s.setLong(2, orderId);
                    s.executeUpdate();
                }

                notify(c, "ORDER_STATUS", "Order #" + orderId + " " + nextStatus.label(),
                        "Order for " + oldOrder.studentName() + " has been changed to " + nextStatus.label() + ".",
                        null, orderId);

                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating order status: " + e.getMessage(), e);
        }
    }
}
