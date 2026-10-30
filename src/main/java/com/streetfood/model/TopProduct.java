package com.streetfood.model;

import java.math.BigDecimal;

public record TopProduct(
        int rank,
        String name,
        String category,
        int unitsSold,
        BigDecimal revenue,
        int stockQuantity,
        String stockStatus
) {}
