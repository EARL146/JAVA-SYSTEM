package com.streetfood.model;
import java.math.BigDecimal;
public class CartItem { public final Product product; private int quantity; public CartItem(Product p,int q){product=p;quantity=q;} public int quantity(){return quantity;} public void setQuantity(int q){quantity=q;} public BigDecimal subtotal(){return product.price().multiply(BigDecimal.valueOf(quantity));} }
