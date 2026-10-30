package com.streetfood.dao;

import com.streetfood.model.SalesReport;
import com.streetfood.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalesReportDao {

    public long submitReport(String studentIdentifier, String studentName, String reportTitle,
                             String itemsSold, BigDecimal totalSales, String paymentMethod, String studentNotes) {
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (studentName == null || studentName.trim().isBlank()) {
            throw new IllegalArgumentException("Student Name is required.");
        }
        if (reportTitle == null || reportTitle.trim().isBlank()) {
            throw new IllegalArgumentException("Report Title is required.");
        }
        if (itemsSold == null || itemsSold.trim().isBlank()) {
            throw new IllegalArgumentException("Items Sold description is required.");
        }
        if (totalSales == null || totalSales.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total sales amount must be a positive number.");
        }

        String sql = "INSERT INTO student_sales_reports(student_identifier, student_name, report_title, items_sold, total_sales, payment_method, student_notes, status) " +
                     "VALUES(?, ?, ?, ?, ?, ?, ?, 'PENDING')";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            s.setString(1, studentIdentifier.trim());
            s.setString(2, studentName.trim());
            s.setString(3, reportTitle.trim());
            s.setString(4, itemsSold.trim());
            s.setBigDecimal(5, totalSales);
            s.setString(6, (paymentMethod != null && !paymentMethod.isBlank()) ? paymentMethod.trim() : "CASH");
            s.setString(7, (studentNotes != null) ? studentNotes.trim() : "");
            s.executeUpdate();

            long reportId = 0;
            try (ResultSet rs = s.getGeneratedKeys()) {
                if (rs.next()) {
                    reportId = rs.getLong(1);
                }
            }

            // Notify admin about new sales report submission
            try (PreparedStatement notif = c.prepareStatement(
                    "INSERT INTO notifications(type, title, message) VALUES(?, ?, ?)")) {
                notif.setString(1, "NEW_SALES_REPORT");
                notif.setString(2, "New Sales Report #" + reportId);
                notif.setString(3, "Student " + studentName.trim() + " submitted sales report '" + reportTitle.trim() + "' totaling ₱" + totalSales);
                notif.executeUpdate();
            }

            return reportId;
        } catch (SQLException e) {
            throw new RuntimeException("Error submitting sales report: " + e.getMessage(), e);
        }
    }

    public List<SalesReport> getReportsByStudent(String studentIdentifier) {
        List<SalesReport> list = new ArrayList<>();
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) return list;

        String sql = "SELECT * FROM student_sales_reports WHERE student_identifier = ? ORDER BY created_at DESC";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, studentIdentifier.trim());
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching student sales reports: " + e.getMessage(), e);
        }
    }

    public List<SalesReport> getAllReports(String statusFilter) {
        List<SalesReport> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM student_sales_reports WHERE 1=1 ");
        if (statusFilter != null && !statusFilter.equalsIgnoreCase("ALL") && !statusFilter.isBlank()) {
            sql.append("AND status = ? ");
        }
        sql.append("ORDER BY created_at DESC");

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.equalsIgnoreCase("ALL") && !statusFilter.isBlank()) {
                s.setString(1, statusFilter.trim());
            }
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching sales reports: " + e.getMessage(), e);
        }
    }

    public void respondToReport(long reportId, String status, String adminResponse, String adminUsername) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status is required (VERIFIED, REJECTED, or PENDING).");
        }

        String sql = "UPDATE student_sales_reports " +
                     "SET status = ?, admin_response = ?, responded_by = ?, responded_at = CURRENT_TIMESTAMP " +
                     "WHERE id = ?";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, status.trim());
            s.setString(2, (adminResponse != null) ? adminResponse.trim() : "");
            s.setString(3, (adminUsername != null) ? adminUsername.trim() : "Admin");
            s.setLong(4, reportId);
            s.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving admin response: " + e.getMessage(), e);
        }
    }

    public int getPendingReportsCount() {
        String sql = "SELECT COUNT(*) FROM student_sales_reports WHERE status = 'PENDING'";
        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    private SalesReport map(ResultSet rs) throws SQLException {
        Timestamp respTs = rs.getTimestamp("responded_at");
        Timestamp creatTs = rs.getTimestamp("created_at");

        return new SalesReport(
                rs.getLong("id"),
                rs.getString("student_identifier"),
                rs.getString("student_name"),
                rs.getString("report_title"),
                rs.getString("items_sold"),
                rs.getBigDecimal("total_sales"),
                rs.getString("payment_method"),
                rs.getString("student_notes"),
                rs.getString("status"),
                rs.getString("admin_response"),
                rs.getString("responded_by"),
                (respTs != null) ? respTs.toLocalDateTime() : null,
                (creatTs != null) ? creatTs.toLocalDateTime() : null
        );
    }
}
