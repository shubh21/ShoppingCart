package org.example.controller;

import org.example.model.CartItem;
import java.math.BigDecimal;
import java.util.List;

public record ShoppingCartResponse (
    BigDecimal subtotal,
    BigDecimal taxPayable,
    BigDecimal totalPayable,
    List<CartItem> cartItems
) {}
