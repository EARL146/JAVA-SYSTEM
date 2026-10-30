package com.streetfood.model;

import java.math.BigDecimal;

public record AnalyticsSummary(
        BigDecimal grandTotalRevenue,
        BigDecimal todayRevenue,
        BigDecimal weekRevenue,
        BigDecimal monthRevenue,
        BigDecimal ordersRevenue,
        BigDecimal verifiedStudentSales,
        BigDecimal pendingStudentSales,
        int totalOrders,
        int completedOrders,
        int pendingOrders,
        int cancelledOrders,
        int totalUnitsSold,
        BigDecimal averageOrderValue,
        double fulfillmentRate
) {}
