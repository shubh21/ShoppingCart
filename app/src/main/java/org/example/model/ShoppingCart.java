package org.example.model;

import com.google.common.base.Strings;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ShoppingCart {

    private final String cartId;
    private final Map<Product, CartItem> cartItems;

    public ShoppingCart(String cartId){
        if(Strings.isNullOrEmpty(cartId)){
            cartId = UUID.randomUUID().toString();
        }
        this.cartId = cartId;
        this.cartItems = new HashMap<>();
    }

    public Map<Product, CartItem> getCartItems() {
        return Map.copyOf(cartItems);
    }

    public String getCartId(){
        return this.cartId;
    }

    public void addOrMergeItems(Product productName, int quantity, BigDecimal unitPrice){

        if(Objects.isNull(unitPrice) || unitPrice.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException(String.format("Invalid unit price of product %s , %s", productName, unitPrice));
        }

        CartItem cartItem = cartItems.getOrDefault(productName, new CartItem(productName));

        cartItem.incrementQuantity(quantity);

        if(cartItem.getQuantity()==0){
            cartItems.remove(productName);
            return;
        }

        cartItem.setUnitPrice(unitPrice);
        cartItems.put(productName, cartItem);
    }
}
