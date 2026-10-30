package com.streetfood.model;

import java.math.BigDecimal;

public record CategorySales(
        String categoryName,
        int itemsSold,
        BigDecimal revenue,
        double percentShare
) {}
