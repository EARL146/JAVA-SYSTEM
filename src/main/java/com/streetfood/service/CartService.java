package com.streetfood.service;

import com.streetfood.dao.CartDao;
import com.streetfood.model.CartItem;
import com.streetfood.model.Product;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartService {

    private final CartDao cartDao = new CartDao();
    private final Map<Long, CartItem> items = new LinkedHashMap<>();
    private String studentIdentifier;
    private String studentName;

    public CartService() {
        this.studentIdentifier = "GUEST";
    }

    public CartService(String studentIdentifier, String studentName) {
        setStudent(studentIdentifier, studentName);
    }

    public void setStudent(String studentIdentifier, String studentName) {
        this.studentIdentifier = (studentIdentifier != null && !studentIdentifier.trim().isBlank())
                ? studentIdentifier.trim()
                : "GUEST";
        this.studentName = studentName;
        // Automatically sync from database
        loadFromDatabase();
    }

    public String getStudentIdentifier() {
        return studentIdentifier;
    }

    public String getStudentName() {
        return studentName;
    }

    public void loadFromDatabase() {
        if (studentIdentifier == null || studentIdentifier.isBlank()) return;
        items.clear();
        try {
            List<CartItem> dbItems = cartDao.loadCart(studentIdentifier);
            for (CartItem ci : dbItems) {
                items.put(ci.product.id(), ci);
            }
            if (studentName == null || studentName.isBlank()) {
                String savedName = cartDao.loadStudentName(studentIdentifier);
                if (savedName != null) {
                    this.studentName = savedName;
                }
            }
        } catch (Exception ignored) {}
    }

    public Collection<CartItem> items() {
        return items.values();
    }

    public CartItem getItem(long productId) {
        return items.get(productId);
    }

    public void add(Product product) {
        if (product == null || !product.available()) {
            throw new IllegalArgumentException("This item is currently out of stock.");
        }
        CartItem existing = items.get(product.id());
        int newQuantity = (existing == null) ? 1 : existing.quantity() + 1;
        if (newQuantity > product.stockQuantity()) {
            throw new IllegalArgumentException("Cannot add more: Only " + product.stockQuantity() + " units available.");
        }

        if (existing == null) {
            existing = new CartItem(product, 1);
            items.put(product.id(), existing);
        } else {
            existing.setQuantity(newQuantity);
        }

        // Persist selection directly to database
        persistItem(product.id(), existing.quantity());
    }

    public void setQuantity(long productId, int quantity) {
        CartItem existing = items.get(productId);
        if (existing == null) return;

        if (quantity <= 0) {
            items.remove(productId);
            try {
                cartDao.removeItem(studentIdentifier, productId);
            } catch (Exception ignored) {}
        } else if (quantity > existing.product.stockQuantity()) {
            throw new IllegalArgumentException("Requested quantity exceeds available stock (" + existing.product.stockQuantity() + ").");
        } else {
            existing.setQuantity(quantity);
            persistItem(productId, quantity);
        }
    }

    public void remove(long productId) {
        items.remove(productId);
        try {
            cartDao.removeItem(studentIdentifier, productId);
        } catch (Exception ignored) {}
    }

    public void clear() {
        items.clear();
        try {
            cartDao.clearCart(studentIdentifier);
        } catch (Exception ignored) {}
    }

    private void persistItem(long productId, int quantity) {
        try {
            cartDao.saveOrUpdate(studentIdentifier, studentName, productId, quantity);
        } catch (Exception ignored) {}
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int count() {
        return items.values().stream().mapToInt(CartItem::quantity).sum();
    }

    public BigDecimal total() {
        return items.values().stream()
                .map(CartItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
