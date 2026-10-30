package com.streetfood.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(
        long id,
        String studentName,
        String studentIdentifier,
        String itemsSummary,
        BigDecimal totalAmount,
        OrderStatus status,
        LocalDateTime createdAt
) {
    @Override
    public String toString() {
        return "#" + id + " - " + studentName + " (" + status.label() + ")";
    }
}
