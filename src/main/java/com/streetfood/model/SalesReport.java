package com.streetfood.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SalesReport(
        long id,
        String studentIdentifier,
        String studentName,
        String reportTitle,
        String itemsSold,
        BigDecimal totalSales,
        String paymentMethod,
        String studentNotes,
        String status,
        String adminResponse,
        String respondedBy,
        LocalDateTime respondedAt,
        LocalDateTime createdAt
) {
    @Override
    public String toString() {
        return "#" + id + " - " + reportTitle + " (" + status + ") - ₱" + totalSales;
    }
}
