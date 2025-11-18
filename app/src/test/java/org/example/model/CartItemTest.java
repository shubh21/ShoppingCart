package org.example.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
public class CartItemTest {

    @Test
    void givenProductName_whenDefaultConstructorInvoked_thenCreateNewCartItemObject() {
        // Given
        Product productName = Product.CHEERIOS;

        // When
        CartItem cartItem = new CartItem(productName);

        // Then
        assertNotNull(cartItem);
        assertEquals(0, cartItem.getQuantity());
        assertEquals(BigDecimal.ZERO, cartItem.getUnitPrice());
    }

    @Test
    void shouldCreateCartItemWithFullConstructor_WhenAllFieldsProvided() {
        // Given
        Product productName = Product.WEETABIX;
        int quantity = 2;
        BigDecimal unitPrice = new BigDecimal("999.99");

        // When
        CartItem cartItem = new CartItem(productName, quantity, unitPrice);

        // Then
        assertNotNull(cartItem);
        assertEquals(quantity, cartItem.getQuantity());
        assertEquals(unitPrice, cartItem.getUnitPrice());
    }

    @Test
    void givenCartItemObject_whenQuantityIsRetrieved_thenShouldReturnCorrectQuantity() {
        // Given
        CartItem cartItem = new CartItem(Product.WEETABIX, 5, BigDecimal.TEN);

        // When & Then
        assertEquals(Integer.valueOf(5), cartItem.getQuantity()); // Note: Returns Integer
    }

    @Test
    void givenCartItemObject_whenUnitPriceIsRetrieved_thenShouldReturnCorrectUnitPrice() {
        // Given
        BigDecimal expectedPrice = BigDecimal.TEN;
        CartItem cartItem = new CartItem(Product.CHEERIOS, 1, expectedPrice);

        // When & Then
        assertEquals(expectedPrice, cartItem.getUnitPrice());
    }

    @Test
    void givenCartItemObject_whenUnitPriceIsSet_thenUpdateUnitPrice() {
        // Given
        CartItem cartItem = new CartItem(Product.CHEERIOS);
        BigDecimal newPrice = BigDecimal.ONE;

        // When
        cartItem.setUnitPrice(newPrice);

        // Then
        assertEquals(newPrice, cartItem.getUnitPrice());
    }

    @Test
    void givenCartItemObject_whenUnitPriceIsSetToNegative_thenThrowException() {
        // Given
        CartItem cartItem = new CartItem(Product.CHEERIOS);
        BigDecimal newPrice = new BigDecimal(-10);

        // When -Then
        assertThatThrownBy(() -> cartItem.setUnitPrice(newPrice))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("unit price for an item can not go below zero or be null");

    }

    @Test
    void givenCartItemObject_whenUnitPriceIsNull_thenThrowException() {
        // Given
        CartItem cartItem = new CartItem(Product.CHEERIOS);

        // When & Then
        assertThatThrownBy(() -> cartItem.setUnitPrice(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("unit price for an item can not go below zero or be null");
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2, 3",
            "0, 0, 0",
            "3, -1, 2",
            "0, 5, 5"
    })
    void givenNewQuantity_whenIncrementQuantityIsCalledWithTotalQuantityBeingPositive_thenShouldUpdateQuantity(int initialQuantity, int increment, int expectedQuantity) {
        // Given
        CartItem cartItem = new CartItem(Product.CHEERIOS, initialQuantity, BigDecimal.ONE);

        // When
        cartItem.incrementQuantity(increment);

        // Then
        assertEquals(expectedQuantity, cartItem.getQuantity());
    }

    @ParameterizedTest
    @CsvSource({
            "0, -1",
            "2, -3",
            "5, -10"
    })
    void givenNewQuantity_whenIncrementQuantityIsCalledWithTotalQuantityGettingNegative_thenShouldThrowException(int initialQuantity, int increment) {
        // Given
        CartItem cartItem = new CartItem(Product.CHEERIOS, initialQuantity, new BigDecimal("100.00"));

        // When & Then
        assertThatThrownBy(() -> cartItem.incrementQuantity(increment))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("totalPayable quantity can not go below zero");
    }
}
