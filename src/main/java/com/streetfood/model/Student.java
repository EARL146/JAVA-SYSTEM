package com.streetfood.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Student(
        long id,
        String studentIdentifier,
        String fullName,
        String courseYear,
        String contactNumber,
        LocalDateTime createdAt,
        int totalOrders,
        BigDecimal totalSpent
) {
    public Student(long id, String studentIdentifier, String fullName, String courseYear, String contactNumber, LocalDateTime createdAt) {
        this(id, studentIdentifier, fullName, courseYear, contactNumber, createdAt, 0, BigDecimal.ZERO);
    }

    public Student withStats(int ordersCount, BigDecimal spent) {
        return new Student(
                this.id,
                this.studentIdentifier,
                this.fullName,
                this.courseYear,
                this.contactNumber,
                this.createdAt,
                ordersCount,
                spent != null ? spent : BigDecimal.ZERO
        );
    }

    @Override
    public String toString() {
        if (fullName == null || fullName.isBlank()) {
            return studentIdentifier;
        }
        return fullName + " (" + studentIdentifier + ")";
    }
}
