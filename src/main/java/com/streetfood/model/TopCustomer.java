package com.streetfood.model;

import java.math.BigDecimal;

public record TopCustomer(
        int rank,
        String studentName,
        String studentIdentifier,
        int ordersCount,
        BigDecimal totalSpent
) {}
