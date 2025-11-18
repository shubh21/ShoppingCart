package org.example.controller;

import org.example.configuration.NotZero;
import org.example.model.Product;

public record ShoppingCartAddRequest(
        Product productName,

        @NotZero(message = "Quantity can not be Zero/0")
        int quantity,

        String shoppingCartId
){}