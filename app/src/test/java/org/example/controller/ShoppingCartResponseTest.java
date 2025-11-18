package org.example.controller;

import org.example.model.CartItem;
import org.example.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class ShoppingCartResponseTest{

    @Test
    void givenAllValidFields_thenCreateValidShoppingCartResponse() {
        // Given
        BigDecimal subtotal = new BigDecimal("10.00");
        BigDecimal tax = new BigDecimal("12.50");
        BigDecimal total = new BigDecimal("11.25");
        List<CartItem> cartItems = List.of(
                new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00")));

        // When
        ShoppingCartResponse response = new ShoppingCartResponse(subtotal, tax, total, cartItems);

        // Then
        assertEquals(subtotal, response.subtotal());
        assertEquals(tax, response.taxPayable());
        assertEquals(total, response.totalPayable());
        assertEquals(cartItems, response.cartItems());

        assertNotNull(response.cartItems());
        assertEquals(response.cartItems().size(), 1);

    }

    @Test
    void givenEmptyCart_whenResponseIsCreated_thenResponseWithZeroAmountAndEmptyCartBeCreated() {
        // Given
        List<CartItem> emptyItems = Collections.emptyList();

        // When
        ShoppingCartResponse response = new ShoppingCartResponse(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, emptyItems);

        // Then
        assertEquals(BigDecimal.ZERO, response.subtotal());
        assertEquals(BigDecimal.ZERO, response.taxPayable());
        assertEquals(BigDecimal.ZERO, response.totalPayable());
        assertEquals(emptyItems, response.cartItems());
        assertTrue(response.cartItems().isEmpty());
    }

    @Test
    void givenNullCart_whenResponseIsCreated_thenResponseWithZeroAmountAndEmptyCartBeCreated() {

        // When
        ShoppingCartResponse response = new ShoppingCartResponse(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);

        // Then
        assertEquals(BigDecimal.ZERO, response.subtotal());
        assertEquals(BigDecimal.ZERO, response.taxPayable());
        assertEquals(BigDecimal.ZERO, response.totalPayable());
        assertNull(response.cartItems());
    }


    @Test
    void givenSameAttributes_whenHashCodeAndEqualsAreChecked_thenObjectsShouldBeIdentical() {
        // Given
        BigDecimal subtotal = new BigDecimal("10.00");
        BigDecimal tax = new BigDecimal("12.50");
        BigDecimal total = new BigDecimal("11.25");
        List<CartItem> cartItems = List.of(
                new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00"))
        );

        // When
        ShoppingCartResponse response1 = new ShoppingCartResponse(subtotal, tax, total, cartItems);
        ShoppingCartResponse response2 = new ShoppingCartResponse(subtotal, tax, total, cartItems);

        // Then
        assertEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    void givenDifferentProductName_whenHashCodeAndEqualsAreChecked_thenObjectsShouldDiffer() {
        // Given
        BigDecimal subtotal = new BigDecimal("10.00");
        BigDecimal tax = new BigDecimal("12.50");
        BigDecimal total = new BigDecimal("11.25");
        List<CartItem> cartItems1 = List.of(new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00")));
        List<CartItem> cartItems2 = List.of(new CartItem(Product.WEETABIX, 1, new BigDecimal("10.00")));

        // When
        ShoppingCartResponse response1 = new ShoppingCartResponse(subtotal, tax, total, cartItems1);
        ShoppingCartResponse response2 = new ShoppingCartResponse(subtotal, tax, total, cartItems2);

        // Then
        assertNotEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    void givenDifferentSubtotal_whenHashCodeAndEqualsAreChecked_thenObjectsShouldDiffer() {
        // Given
        BigDecimal subtotal1 = new BigDecimal("10.00");
        BigDecimal subtotal2 = new BigDecimal("20.00");
        BigDecimal tax = new BigDecimal("12.50");
        BigDecimal total = new BigDecimal("11.25");
        List<CartItem> cartItems = List.of(
                new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00"))
        );

        // When
        ShoppingCartResponse response1 = new ShoppingCartResponse(subtotal1, tax, total, cartItems);
        ShoppingCartResponse response2 = new ShoppingCartResponse(subtotal2, tax, total, cartItems);

        // Then
        assertNotEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    void givenDifferentTaxRates_whenHashCodeAndEqualsAreChecked_thenObjectsShouldDiffer() {
        // Given
        BigDecimal subtotal = new BigDecimal("10.00");
        BigDecimal tax1 = new BigDecimal("12.50");
        BigDecimal tax2 = new BigDecimal("25.00");
        BigDecimal total = new BigDecimal("11.25");
        List<CartItem> cartItems = List.of(
                new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00"))
        );

        // When
        ShoppingCartResponse response1 = new ShoppingCartResponse(subtotal, tax1, total, cartItems);
        ShoppingCartResponse response2 = new ShoppingCartResponse(subtotal, tax2, total, cartItems);

        // Then
        assertNotEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    void givenDifferentTotalValues_whenHashCodeAndEqualsAreChecked_thenObjectsShouldDiffer() {
        // Given
        BigDecimal subtotal = new BigDecimal("10.00");
        BigDecimal tax = new BigDecimal("12.50");
        BigDecimal total1 = new BigDecimal("11.25");
        BigDecimal total2 = new BigDecimal("12.50");
        List<CartItem> cartItems = List.of(
                new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00"))
        );

        // When
        ShoppingCartResponse response1 = new ShoppingCartResponse(subtotal, tax, total1, cartItems);
        ShoppingCartResponse response2 = new ShoppingCartResponse(subtotal, tax, total2, cartItems);

        // Then
        assertNotEquals(response1.hashCode(), response2.hashCode());
    }

    @Test
    void givenDifferentCartItemsOrder_whenHashCodeAndEqualsAreChecked_thenObjectsShouldDiffer() {
        // Given
        BigDecimal subtotal = new BigDecimal("20");
        BigDecimal tax = new BigDecimal("12.50");
        BigDecimal total = new BigDecimal("25");
        List<CartItem> cartItems1 = List.of(new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00")),
                new CartItem(Product.WEETABIX, 1, new BigDecimal("10")));
        List<CartItem> cartItems2 = List.of(new CartItem(Product.WEETABIX, 1, new BigDecimal("10.00")),
                new CartItem(Product.CHEERIOS, 1, new BigDecimal("10.00")));

        // When
        ShoppingCartResponse response1 = new ShoppingCartResponse(subtotal, tax, total, cartItems1);
        ShoppingCartResponse response2 = new ShoppingCartResponse(subtotal, tax, total, cartItems2);

        // Then
        assertNotEquals(response1.hashCode(), response2.hashCode());
        assertNotEquals(response1, response2);
    }
}
