package com.streetfood.model;

public enum OrderStatus {
    PENDING, CONFIRMED, PREPARING, READY_FOR_PICKUP, COMPLETED, CANCELLED;
    public String label() { return name().replace('_', ' '); }
}
