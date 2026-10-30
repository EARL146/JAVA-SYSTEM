package com.streetfood.dao;

import com.streetfood.model.Student;
import com.streetfood.util.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {

    public StudentDao() {
        ensureTableExists();
    }

    private void ensureTableExists() {
        String sql = "CREATE TABLE IF NOT EXISTS students (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                "student_identifier VARCHAR(80) NOT NULL UNIQUE, " +
                "full_name VARCHAR(120) NOT NULL, " +
                "course_year VARCHAR(80) DEFAULT '', " +
                "contact_number VARCHAR(60) DEFAULT '', " +
                "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "INDEX idx_students_identifier(student_identifier), " +
                "INDEX idx_students_name(full_name)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;";
        try (Connection c = Database.connection();
             Statement s = c.createStatement()) {
            s.execute(sql);
        } catch (Exception ignored) {}
    }

    public Student registerOrUpdate(String studentIdentifier, String fullName, String courseYear, String contactNumber) {
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (fullName == null || fullName.trim().isBlank()) {
            throw new IllegalArgumentException("Student Full Name cannot be empty.");
        }

        String trimmedId = studentIdentifier.trim();
        String trimmedName = fullName.trim();
        String trimmedCourse = courseYear != null ? courseYear.trim() : "";
        String trimmedContact = contactNumber != null ? contactNumber.trim() : "";

        String sql = "INSERT INTO students(student_identifier, full_name, course_year, contact_number) " +
                "VALUES(?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE " +
                "full_name = VALUES(full_name), " +
                "course_year = IF(VALUES(course_year) != '', VALUES(course_year), course_year), " +
                "contact_number = IF(VALUES(contact_number) != '', VALUES(contact_number), contact_number)";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, trimmedId);
            s.setString(2, trimmedName);
            s.setString(3, trimmedCourse);
            s.setString(4, trimmedContact);
            s.executeUpdate();
            return findByIdentifier(trimmedId);
        } catch (SQLException e) {
            throw new RuntimeException("Database error saving student account: " + e.getMessage(), e);
        }
    }

    public Student findByIdentifier(String studentIdentifier) {
        if (studentIdentifier == null || studentIdentifier.trim().isBlank()) return null;
        String sql = "SELECT s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at, " +
                "COUNT(o.id) AS total_orders, COALESCE(SUM(o.total_amount), 0) AS total_spent " +
                "FROM students s " +
                "LEFT JOIN orders o ON s.student_identifier = o.student_identifier " +
                "WHERE s.student_identifier = ? " +
                "GROUP BY s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, studentIdentifier.trim());
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next()) {
                    return mapRowWithStats(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding student: " + e.getMessage());
        }
        return null;
    }

    public Student findById(long id) {
        String sql = "SELECT s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at, " +
                "COUNT(o.id) AS total_orders, COALESCE(SUM(o.total_amount), 0) AS total_spent " +
                "FROM students s " +
                "LEFT JOIN orders o ON s.student_identifier = o.student_identifier " +
                "WHERE s.id = ? " +
                "GROUP BY s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setLong(1, id);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next()) {
                    return mapRowWithStats(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding student by ID: " + e.getMessage());
        }
        return null;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at, " +
                "COUNT(o.id) AS total_orders, COALESCE(SUM(o.total_amount), 0) AS total_spent " +
                "FROM students s " +
                "LEFT JOIN orders o ON s.student_identifier = o.student_identifier " +
                "GROUP BY s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at " +
                "ORDER BY s.full_name ASC";

        try (Connection c = Database.connection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowWithStats(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all students: " + e.getMessage());
        }
        return list;
    }

    public List<Student> searchStudents(String query) {
        if (query == null || query.trim().isBlank()) {
            return getAllStudents();
        }
        List<Student> list = new ArrayList<>();
        String pattern = "%" + query.trim() + "%";
        String sql = "SELECT s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at, " +
                "COUNT(o.id) AS total_orders, COALESCE(SUM(o.total_amount), 0) AS total_spent " +
                "FROM students s " +
                "LEFT JOIN orders o ON s.student_identifier = o.student_identifier " +
                "WHERE s.student_identifier LIKE ? OR s.full_name LIKE ? OR s.course_year LIKE ? " +
                "GROUP BY s.id, s.student_identifier, s.full_name, s.course_year, s.contact_number, s.created_at " +
                "ORDER BY s.full_name ASC";

        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, pattern);
            s.setString(2, pattern);
            s.setString(3, pattern);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithStats(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
        }
        return list;
    }

    public boolean update(long id, String oldIdentifier, String newIdentifier, String fullName, String courseYear, String contactNumber) {
        String trimmedNewId = newIdentifier.trim();
        String trimmedName = fullName.trim();
        String trimmedCourse = courseYear != null ? courseYear.trim() : "";
        String trimmedContact = contactNumber != null ? contactNumber.trim() : "";
        String trimmedOldId = (oldIdentifier != null && !oldIdentifier.isBlank()) ? oldIdentifier.trim() : trimmedNewId;

        String updateStudentSql = "UPDATE students SET student_identifier = ?, full_name = ?, course_year = ?, contact_number = ? WHERE id = ?";
        String updateOrdersSql = "UPDATE orders SET student_identifier = ?, student_name = ? WHERE student_identifier = ?";
        String updateCartSql = "UPDATE student_cart SET student_identifier = ?, student_name = ? WHERE student_identifier = ?";
        String updateReportsSql = "UPDATE student_sales_reports SET student_identifier = ?, student_name = ? WHERE student_identifier = ?";

        try (Connection c = Database.connection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement s = c.prepareStatement(updateStudentSql)) {
                    s.setString(1, trimmedNewId);
                    s.setString(2, trimmedName);
                    s.setString(3, trimmedCourse);
                    s.setString(4, trimmedContact);
                    s.setLong(5, id);
                    s.executeUpdate();
                }

                // If identifier changed or name changed, cascade to orders, cart, and sales reports
                try (PreparedStatement s = c.prepareStatement(updateOrdersSql)) {
                    s.setString(1, trimmedNewId);
                    s.setString(2, trimmedName);
                    s.setString(3, trimmedOldId);
                    s.executeUpdate();
                }

                try (PreparedStatement s = c.prepareStatement(updateCartSql)) {
                    s.setString(1, trimmedNewId);
                    s.setString(2, trimmedName);
                    s.setString(3, trimmedOldId);
                    s.executeUpdate();
                }

                try (PreparedStatement s = c.prepareStatement(updateReportsSql)) {
                    s.setString(1, trimmedNewId);
                    s.setString(2, trimmedName);
                    s.setString(3, trimmedOldId);
                    s.executeUpdate();
                }

                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating student profile in database: " + e.getMessage(), e);
        }
    }

    public boolean update(long id, String studentIdentifier, String fullName, String courseYear, String contactNumber) {
        Student existing = findById(id);
        String oldId = (existing != null) ? existing.studentIdentifier() : studentIdentifier;
        return update(id, oldId, studentIdentifier, fullName, courseYear, contactNumber);
    }

    public boolean delete(long id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection c = Database.connection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setLong(1, id);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Cannot delete student: " + e.getMessage(), e);
        }
    }

    private Student mapRowWithStats(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime created = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        int ordersCount = rs.getInt("total_orders");
        BigDecimal spent = rs.getBigDecimal("total_spent");
        return new Student(
                rs.getLong("id"),
                rs.getString("student_identifier"),
                rs.getString("full_name"),
                rs.getString("course_year"),
                rs.getString("contact_number"),
                created,
                ordersCount,
                spent != null ? spent : BigDecimal.ZERO
        );
    }
}
