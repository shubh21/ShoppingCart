package org.example.controller;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

public record ShoppingCartAddRequest(
        @NotBlank(message = "Product name cannot be blank")
        String productName,
        int quantity,
        String shoppingCartId
) {
        @AssertTrue(message = "Quantity cannot be zero")
        public boolean isQuantityNotZero() {
                return quantity != 0;
        }
}
