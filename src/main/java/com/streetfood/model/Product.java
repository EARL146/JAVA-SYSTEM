package com.streetfood.model;
import java.math.BigDecimal;
public record Product(long id, long categoryId, String categoryName, String name, String description, BigDecimal price, int stockQuantity, int lowStockThreshold, String imagePath, String status) {
    public boolean available() { return "ACTIVE".equals(status) && stockQuantity > 0; }
    public String inventoryStatus() { return stockQuantity == 0 ? "OUT OF STOCK" : stockQuantity <= lowStockThreshold ? "LOW STOCK" : "NORMAL"; }
    @Override public String toString() { return name; }
}
