package org.example.model;

import java.math.BigDecimal;
import java.util.Objects;

public class CartItem {

    private final Product productName;
    private int quantity;
    private BigDecimal unitPrice;

    public CartItem(Product productName){
        this.productName = productName;
        this.quantity = 0;
        this.unitPrice = BigDecimal.ZERO;
    }

    public CartItem(Product productName, int quantity, BigDecimal unitPrice) {
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Product getProductName() {
        return productName;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public BigDecimal getUnitPrice() {
        return this.unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        if(Objects.isNull(unitPrice) || unitPrice.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("unit price for an item can not go below zero or be null");
        }
        this.unitPrice = unitPrice;
    }

    public void incrementQuantity(int quantity){
        if(this.quantity+quantity<0){
            throw new IllegalArgumentException("totalPayable quantity can not go below zero");
        }
        this.quantity +=quantity;
    }
}
