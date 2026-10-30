package com.streetfood.service;

import com.streetfood.dao.OrderDao;
import com.streetfood.exception.ValidationException;
import com.streetfood.model.OrderStatus;

import java.util.ArrayList;

public class OrderService {

    private final OrderDao dao = new OrderDao();

    public long checkout(String studentName, String studentId, CartService cart) {
        if (studentName == null || studentName.trim().isBlank()) {
            throw new ValidationException("Please enter your Student Name.");
        }
        if (studentId == null || studentId.trim().isBlank()) {
            throw new ValidationException("Please enter your Student ID.");
        }
        if (cart == null || cart.isEmpty()) {
            throw new ValidationException("Your cart is empty. Please add items before checking out.");
        }

        long orderId = dao.checkout(studentName.trim(), studentId.trim(), new ArrayList<>(cart.items()));
        cart.clear();
        return orderId;
    }

    public boolean validTransition(OrderStatus from, OrderStatus to) {
        if (from == to) {
            return true;
        }
        if (to == OrderStatus.CANCELLED) {
            // Cannot cancel completed orders
            return from != OrderStatus.COMPLETED;
        }
        return switch (from) {
            case PENDING -> to == OrderStatus.CONFIRMED;
            case CONFIRMED -> to == OrderStatus.PREPARING;
            case PREPARING -> to == OrderStatus.READY_FOR_PICKUP;
            case READY_FOR_PICKUP -> to == OrderStatus.COMPLETED;
            default -> false;
        };
    }

    public void update(long orderId, OrderStatus from, OrderStatus to) {
        if (!validTransition(from, to)) {
            throw new ValidationException("Invalid status transition: Cannot move from " +
                    from.label() + " to " + to.label() + ".");
        }
        dao.updateStatus(orderId, to);
    }
}
