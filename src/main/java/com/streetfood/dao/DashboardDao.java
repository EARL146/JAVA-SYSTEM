package com.streetfood.dao;

import com.streetfood.model.*;
import com.streetfood.util.Database;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.*;

public class DashboardDao {

    public Map<String, String> metrics() {
        String sql = "SELECT " +
                // Store Order Sales Today (all active non-cancelled orders today)
                "(SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE order_status != 'CANCELLED' AND DATE(created_at) = CURDATE()) AS orders_sales_today, " +
                // Completed Store Orders All-Time
                "(SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE order_status != 'CANCELLED') AS orders_sales_total, " +
                // Student Sales Reports Today (Verified)
                "(SELECT COALESCE(SUM(total_sales), 0) FROM student_sales_reports WHERE status = 'VERIFIED' AND DATE(created_at) = CURDATE()) AS student_sales_today, " +
                // Student Sales Reports Total (Verified)
                "(SELECT COALESCE(SUM(total_sales), 0) FROM student_sales_reports WHERE status = 'VERIFIED') AS student_sales_total, " +
                // Total Orders count
                "(SELECT COUNT(*) FROM orders) AS total_orders, " +
                // Pending Orders
                "(SELECT COUNT(*) FROM orders WHERE order_status = 'PENDING') AS pending_orders, " +
                // Pending Sales Reports from Students
                "(SELECT COUNT(*) FROM student_sales_reports WHERE status = 'PENDING') AS pending_reports, " +
                // Total Active Products
                "(SELECT COUNT(*) FROM products WHERE status = 'ACTIVE') AS total_products, " +
                // Low Stock & Out of Stock
                "(SELECT COUNT(*) FROM products WHERE stock_quantity > 0 AND stock_quantity <= low_stock_threshold) AS low_stock, " +
                "(SELECT COUNT(*) FROM products WHERE stock_quantity = 0) AS out_of_stock";

        Map<String, String> map = new LinkedHashMap<>();
        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) {
                BigDecimal orderToday = r.getBigDecimal("orders_sales_today");
                BigDecimal studentToday = r.getBigDecimal("student_sales_today");
                BigDecimal grandToday = orderToday.add(studentToday);

                BigDecimal orderTotal = r.getBigDecimal("orders_sales_total");
                BigDecimal studentTotal = r.getBigDecimal("student_sales_total");
                BigDecimal grandAllTime = orderTotal.add(studentTotal);

                map.put("Today's Total Sales", formatCurrency(grandToday));
                map.put("Grand Total Revenue", formatCurrency(grandAllTime));
                map.put("Orders Revenue", formatCurrency(orderTotal));
                map.put("Verified Student Sales", formatCurrency(studentTotal));
                map.put("Total Orders Placed", String.valueOf(r.getInt("total_orders")));
                map.put("Pending Orders", String.valueOf(r.getInt("pending_orders")));
                map.put("Pending Sales Reports", String.valueOf(r.getInt("pending_reports")));
                map.put("Active Menu Items", String.valueOf(r.getInt("total_products")));
                map.put("Low Stock Alerts", String.valueOf(r.getInt("low_stock")));
                map.put("Out of Stock", String.valueOf(r.getInt("out_of_stock")));
            }
            return map;
        } catch (SQLException e) {
            throw new RuntimeException("Error loading dashboard metrics: " + e.getMessage(), e);
        }
    }

    public String report() {
        String sql = "SELECT " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' AND DATE(created_at)=CURDATE() THEN total_amount END),0) AS today_orders, " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' AND created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) THEN total_amount END),0) AS week_orders, " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' AND YEAR(created_at)=YEAR(CURDATE()) AND MONTH(created_at)=MONTH(CURDATE()) THEN total_amount END),0) AS month_orders, " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' THEN total_amount END), 0) AS all_orders, " +
                "(SELECT COUNT(*) FROM orders WHERE order_status = 'COMPLETED') AS completed_count, " +
                "(SELECT COUNT(*) FROM orders WHERE order_status = 'PENDING') AS pending_count, " +
                "(SELECT COUNT(*) FROM orders WHERE order_status = 'CANCELLED') AS cancelled_count, " +
                "(SELECT COALESCE(SUM(total_sales),0) FROM student_sales_reports WHERE status = 'VERIFIED') AS verified_student_sales, " +
                "(SELECT COUNT(*) FROM student_sales_reports WHERE status = 'VERIFIED') AS verified_reports_count, " +
                "(SELECT COUNT(*) FROM student_sales_reports WHERE status = 'PENDING') AS pending_reports_count";

        StringBuilder sb = new StringBuilder();
        sb.append("=================================================================\n");
        sb.append("             STREETFOOD COMPLETE BUSINESS & SALES REPORT         \n");
        sb.append("=================================================================\n\n");

        try (Connection c = Database.connection();
             Statement s = c.createStatement()) {

            try (ResultSet r = s.executeQuery(sql)) {
                if (r.next()) {
                    BigDecimal ordersToday = r.getBigDecimal("today_orders");
                    BigDecimal ordersWeek = r.getBigDecimal("week_orders");
                    BigDecimal ordersMonth = r.getBigDecimal("month_orders");
                    BigDecimal ordersAll = r.getBigDecimal("all_orders");
                    BigDecimal studentSales = r.getBigDecimal("verified_student_sales");
                    BigDecimal combinedTotal = ordersAll.add(studentSales);

                    sb.append("1. FINANCIAL OVERVIEW & REVENUE COMBINED:\n");
                    sb.append(String.format("   • Today's Orders Revenue         : %s\n", formatCurrency(ordersToday)));
                    sb.append(String.format("   • Past 7 Days Orders Revenue     : %s\n", formatCurrency(ordersWeek)));
                    sb.append(String.format("   • This Month's Orders Revenue    : %s\n", formatCurrency(ordersMonth)));
                    sb.append(String.format("   • All-Time Store Orders Revenue  : %s\n", formatCurrency(ordersAll)));
                    sb.append(String.format("   • Verified Student Sales Reports : %s (%d reports verified)\n",
                            formatCurrency(studentSales), r.getInt("verified_reports_count")));
                    sb.append("   --------------------------------------------------------------\n");
                    sb.append(String.format("   ★ GRAND TOTAL OVERALL REVENUE    : %s\n\n", formatCurrency(combinedTotal)));

                    sb.append("2. ORDERS & REPORT COUNTS:\n");
                    sb.append(String.format("   • Completed Orders : %d\n", r.getInt("completed_count")));
                    sb.append(String.format("   • Pending Orders   : %d\n", r.getInt("pending_count")));
                    sb.append(String.format("   • Cancelled Orders : %d\n", r.getInt("cancelled_count")));
                    sb.append(String.format("   • Pending Student Sales Reports : %d\n\n", r.getInt("pending_reports_count")));
                }
            }

            sb.append("3. TOP 10 BEST-SELLING STREET FOOD FAVORITES:\n");
            sb.append(String.format("   %-28s %-12s %-15s\n", "Product Name", "Units Sold", "Total Revenue"));
            sb.append("   --------------------------------------------------------------\n");

            String topSql = "SELECT product_name, SUM(quantity) AS qty, SUM(subtotal) AS amount " +
                    "FROM order_items oi JOIN orders o ON o.id = oi.order_id " +
                    "WHERE o.order_status != 'CANCELLED' " +
                    "GROUP BY product_id, product_name " +
                    "ORDER BY qty DESC LIMIT 10";

            try (ResultSet top = s.executeQuery(topSql)) {
                boolean hasRows = false;
                while (top.next()) {
                    hasRows = true;
                    sb.append(String.format("   %-28s %-12d %-15s\n",
                            top.getString(1),
                            top.getInt(2),
                            formatCurrency(top.getBigDecimal(3))));
                }
                if (!hasRows) {
                    sb.append("   No sales recorded yet.\n");
                }
            }

            sb.append("\n=================================================================\n");
            sb.append("Report generated on: ").append(new java.util.Date()).append("\n");
            return sb.toString();
        } catch (SQLException e) {
            throw new RuntimeException("Error generating sales report: " + e.getMessage(), e);
        }
    }

    public AnalyticsSummary getAnalyticsSummary(String period) {
        String orderDateClause = getDateClause(period, "created_at");
        String reportDateClause = getDateClause(period, "created_at");

        String sql = "SELECT " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED'" + orderDateClause + " THEN total_amount END), 0) AS period_orders_revenue, " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' THEN total_amount END), 0) AS all_orders_revenue, " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' AND DATE(created_at) = CURDATE() THEN total_amount END), 0) AS today_orders_revenue, " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' AND created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) THEN total_amount END), 0) AS week_orders_revenue, " +
                "COALESCE(SUM(CASE WHEN order_status != 'CANCELLED' AND YEAR(created_at) = YEAR(CURDATE()) AND MONTH(created_at) = MONTH(CURDATE()) THEN total_amount END), 0) AS month_orders_revenue, " +
                "(SELECT COALESCE(SUM(total_sales), 0) FROM student_sales_reports WHERE status = 'VERIFIED'" + reportDateClause + ") AS verified_student_sales, " +
                "(SELECT COALESCE(SUM(total_sales), 0) FROM student_sales_reports WHERE status = 'PENDING'" + reportDateClause + ") AS pending_student_sales, " +
                "COUNT(CASE WHEN 1=1" + orderDateClause + " THEN 1 END) AS total_orders, " +
                "COUNT(CASE WHEN order_status = 'COMPLETED'" + orderDateClause + " THEN 1 END) AS completed_orders, " +
                "COUNT(CASE WHEN order_status = 'PENDING'" + orderDateClause + " THEN 1 END) AS pending_orders, " +
                "COUNT(CASE WHEN order_status = 'CANCELLED'" + orderDateClause + " THEN 1 END) AS cancelled_orders, " +
                "(SELECT COALESCE(SUM(oi.quantity), 0) FROM order_items oi JOIN orders o ON o.id = oi.order_id WHERE o.order_status != 'CANCELLED'" + (orderDateClause.replace("created_at", "o.created_at")) + ") AS total_units_sold " +
                "FROM orders";

        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {

            if (rs.next()) {
                BigDecimal ordersRev = rs.getBigDecimal("period_orders_revenue");
                BigDecimal todayRev = rs.getBigDecimal("today_orders_revenue");
                BigDecimal weekRev = rs.getBigDecimal("week_orders_revenue");
                BigDecimal monthRev = rs.getBigDecimal("month_orders_revenue");
                BigDecimal verifiedStudent = rs.getBigDecimal("verified_student_sales");
                BigDecimal pendingStudent = rs.getBigDecimal("pending_student_sales");

                BigDecimal grandTotal = ordersRev.add(verifiedStudent);

                int totalOrders = rs.getInt("total_orders");
                int completedOrders = rs.getInt("completed_orders");
                int pendingOrders = rs.getInt("pending_orders");
                int cancelledOrders = rs.getInt("cancelled_orders");
                int totalUnits = rs.getInt("total_units_sold");

                BigDecimal aov = (totalOrders > 0)
                        ? ordersRev.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;

                double fulfillmentRate = (totalOrders > 0)
                        ? (completedOrders * 100.0 / Math.max(1, totalOrders))
                        : 100.0;

                return new AnalyticsSummary(
                        grandTotal,
                        todayRev,
                        weekRev,
                        monthRev,
                        ordersRev,
                        verifiedStudent,
                        pendingStudent,
                        totalOrders,
                        completedOrders,
                        pendingOrders,
                        cancelledOrders,
                        totalUnits,
                        aov,
                        Math.round(fulfillmentRate * 10.0) / 10.0
                );
            }
        } catch (SQLException e) {
            System.err.println("Error fetching analytics summary: " + e.getMessage());
        }

        return new AnalyticsSummary(
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, 0, 0, 0, 0, BigDecimal.ZERO, 100.0
        );
    }

    public List<TopProduct> getTopProducts(String period, int limit) {
        List<TopProduct> list = new ArrayList<>();
        String orderDateClause = getDateClause(period, "o.created_at");
        int max = limit > 0 ? limit : 10;

        String sql = "SELECT p.name, COALESCE(c.name, 'Uncategorized') AS category, " +
                "SUM(oi.quantity) AS qty, SUM(oi.subtotal) AS revenue, " +
                "COALESCE(p.stock_quantity, 0) AS stock_qty, " +
                "COALESCE(p.low_stock_threshold, 5) AS threshold " +
                "FROM order_items oi " +
                "JOIN orders o ON o.id = oi.order_id " +
                "LEFT JOIN products p ON p.id = oi.product_id " +
                "LEFT JOIN categories c ON c.id = p.category_id " +
                "WHERE o.order_status != 'CANCELLED'" + orderDateClause + " " +
                "GROUP BY oi.product_id, p.name, c.name, p.stock_quantity, p.low_stock_threshold " +
                "ORDER BY qty DESC, revenue DESC LIMIT " + max;

        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            int rank = 1;
            while (rs.next()) {
                int stock = rs.getInt("stock_qty");
                int threshold = rs.getInt("threshold");
                String status = (stock == 0) ? "OUT OF STOCK" : (stock <= threshold) ? "LOW STOCK" : "IN STOCK";

                list.add(new TopProduct(
                        rank++,
                        rs.getString("name") != null ? rs.getString("name") : "Unknown Item",
                        rs.getString("category"),
                        rs.getInt("qty"),
                        rs.getBigDecimal("revenue") != null ? rs.getBigDecimal("revenue") : BigDecimal.ZERO,
                        stock,
                        status
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching top products: " + e.getMessage());
        }
        return list;
    }

    public List<CategorySales> getCategorySales(String period) {
        List<CategorySales> list = new ArrayList<>();
        String orderDateClause = getDateClause(period, "o.created_at");

        String sql = "SELECT c.name, " +
                "COALESCE(SUM(oi.quantity), 0) AS qty, " +
                "COALESCE(SUM(oi.subtotal), 0) AS revenue " +
                "FROM categories c " +
                "LEFT JOIN products p ON p.category_id = c.id " +
                "LEFT JOIN order_items oi ON oi.product_id = p.id " +
                "LEFT JOIN orders o ON o.id = oi.order_id AND o.order_status != 'CANCELLED'" + orderDateClause + " " +
                "GROUP BY c.id, c.name " +
                "ORDER BY revenue DESC, qty DESC";

        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {

            BigDecimal totalRev = BigDecimal.ZERO;
            List<CategorySales> raw = new ArrayList<>();
            while (rs.next()) {
                BigDecimal rev = rs.getBigDecimal("revenue");
                totalRev = totalRev.add(rev != null ? rev : BigDecimal.ZERO);
                raw.add(new CategorySales(rs.getString("name"), rs.getInt("qty"), rev != null ? rev : BigDecimal.ZERO, 0.0));
            }

            for (CategorySales cs : raw) {
                double pct = (totalRev.compareTo(BigDecimal.ZERO) > 0)
                        ? cs.revenue().doubleValue() / totalRev.doubleValue() * 100.0
                        : 0.0;
                list.add(new CategorySales(cs.categoryName(), cs.itemsSold(), cs.revenue(), Math.round(pct * 10.0) / 10.0));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching category sales: " + e.getMessage());
        }
        return list;
    }

    public List<TopCustomer> getTopCustomers(String period, int limit) {
        List<TopCustomer> list = new ArrayList<>();
        String orderDateClause = getDateClause(period, "o.created_at");
        int max = limit > 0 ? limit : 5;

        String sql = "SELECT o.student_name, o.student_identifier, " +
                "COUNT(o.id) AS orders_count, " +
                "COALESCE(SUM(o.total_amount), 0) AS total_spent " +
                "FROM orders o " +
                "WHERE o.order_status != 'CANCELLED'" + orderDateClause + " " +
                "AND o.student_identifier IS NOT NULL AND o.student_identifier != '' " +
                "GROUP BY o.student_identifier, o.student_name " +
                "ORDER BY total_spent DESC, orders_count DESC LIMIT " + max;

        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            int rank = 1;
            while (rs.next()) {
                list.add(new TopCustomer(
                        rank++,
                        rs.getString("student_name") != null ? rs.getString("student_name") : "Student",
                        rs.getString("student_identifier"),
                        rs.getInt("orders_count"),
                        rs.getBigDecimal("total_spent")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching top customers: " + e.getMessage());
        }
        return list;
    }

    private String getDateClause(String period, String column) {
        if (period == null) return "";
        return switch (period.toUpperCase()) {
            case "TODAY" -> " AND DATE(" + column + ") = CURDATE() ";
            case "WEEK" -> " AND " + column + " >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) ";
            case "MONTH" -> " AND YEAR(" + column + ") = YEAR(CURDATE()) AND MONTH(" + column + ") = MONTH(CURDATE()) ";
            default -> "";
        };
    }

    public List<Notification> notifications() {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications ORDER BY created_at DESC LIMIT 100";
        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Notification(
                        rs.getLong("id"),
                        rs.getString("type"),
                        rs.getString("title"),
                        rs.getString("message"),
                        rs.getBoolean("is_read"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error loading notifications: " + e.getMessage(), e);
        }
    }

    public void read(long id) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setLong(1, id);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error marking notification as read: " + e.getMessage(), e);
        }
    }

    public void readAll() {
        String sql = "UPDATE notifications SET is_read = TRUE";
        try (Connection c = Database.connection();
             Statement s = c.createStatement()) {
            s.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Error marking all notifications as read: " + e.getMessage(), e);
        }
    }

    public int unread() {
        String sql = "SELECT COUNT(*) FROM notifications WHERE is_read = FALSE";
        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error checking unread notifications: " + e.getMessage(), e);
        }
    }

    private static String formatCurrency(BigDecimal amount) {
        if (amount == null) return "₱0.00";
        return "₱" + String.format("%,.2f", amount);
    }
}
