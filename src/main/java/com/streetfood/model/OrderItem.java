package com.streetfood.model;
import java.math.BigDecimal;
public record OrderItem(long productId,String productName,int quantity,BigDecimal price,BigDecimal subtotal) { }
