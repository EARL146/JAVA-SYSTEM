package com.streetfood.model;

import java.time.LocalDateTime;

public record AuditLog(
        long id,
        String actionType,
        Long productId,
        String productName,
        String details,
        String adminUsername,
        LocalDateTime createdAt
) {
    @Override
    public String toString() {
        return "[" + actionType + "] " + productName + ": " + details + " (by " + adminUsername + ")";
    }
}
