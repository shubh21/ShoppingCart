package org.example.service;

import org.example.model.Product;
import org.example.model.ShoppingCart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class CartCalculationServiceTest {

    private CartCalculationService cartCalculationService;
    private static final BigDecimal TAX_RATE = new BigDecimal("12.5");
    private static final int SCALE = 2;
    private static final String SHOPPING_CART_ID = UUID.randomUUID().toString();

    @BeforeEach
    void setUp() {
        cartCalculationService = new CartCalculationService(TAX_RATE, SCALE);
    }

    @Test
    void givenEmptyShoppingCart_whenCalculateCartTotals_thenReturnsZeroTotals() {
        // Given
        ShoppingCart emptyCart = new ShoppingCart(SHOPPING_CART_ID);

        // When
        Map<String, BigDecimal> totals = cartCalculationService.calculateCartTotals(emptyCart);

        // Then
        assertEquals(totals.size(),3);
        assertEquals(BigDecimal.ZERO, totals.get("subtotal"));
        assertEquals(BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP), totals.get("taxPayable"));
        assertEquals(BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP), totals.get("totalPayable"));
    }

    @Test
    void givenShoppingCartWithOneItem_whenCalculateCartTotals_thenReturnsCorrectTotals() {
        // Given
        ShoppingCart cart = new ShoppingCart(SHOPPING_CART_ID);
        cart.addOrMergeItems(Product.CHEERIOS, 2, new BigDecimal("100.00"));

        // When
        Map<String, BigDecimal> totals = cartCalculationService.calculateCartTotals(cart);

        // Then
        BigDecimal expectedSubtotal = new BigDecimal("200.00");
        BigDecimal expectedTax = new BigDecimal("25.00");
        BigDecimal expectedTotal = new BigDecimal("225.00");

        assertEquals(totals.size(),3);
        assertEquals(expectedSubtotal, totals.get("subtotal"));
        assertEquals(expectedTax.setScale(SCALE, RoundingMode.HALF_UP), totals.get("taxPayable"));
        assertEquals(expectedTotal.setScale(SCALE, RoundingMode.HALF_UP), totals.get("totalPayable"));
    }

    @Test
    void givenShoppingCartWithMultipleItems_whenCalculateCartTotals_thenReturnsCorrectTotals() {
        // Given
        ShoppingCart cart = new ShoppingCart(SHOPPING_CART_ID);
        cart.addOrMergeItems(Product.CHEERIOS, 1, new BigDecimal("100.00")); // 100
        cart.addOrMergeItems(Product.WEETABIX, 2, new BigDecimal("50.00"));  // 100

        // When
        Map<String, BigDecimal> totals = cartCalculationService.calculateCartTotals(cart);

        // Then
        BigDecimal expectedSubtotal = new BigDecimal("200.00");
        BigDecimal expectedTax = new BigDecimal("25.00");
        BigDecimal expectedTotal = new BigDecimal("225.00");

        assertEquals(totals.size(),3);
        assertEquals(expectedSubtotal, totals.get("subtotal"));
        assertEquals(expectedTax.setScale(SCALE, RoundingMode.HALF_UP), totals.get("taxPayable"));
        assertEquals(expectedTotal.setScale(SCALE, RoundingMode.HALF_UP), totals.get("totalPayable"));
    }

    @ParameterizedTest
    @CsvSource({
            "12.50, 1.56",   // 12.50 * 0.125 = 1.5625 -> 1.57
            "12.55, 1.57",   // 12.55 * 0.125 = 1.5638 -> 1.56
            "0.00, 0.00",    // Zero subtotal -> 0
            "999.99, 125.00" // 999.99 * 0.125 = 124.99875 -> 125
    })
    void givenShoppingCartWithSubtotal_whenCalculateCartTotals_thenAppliesCeilingRoundingToTaxAndTotal(String subtotalStr, String expectedTaxStr) {
        // Given
        BigDecimal subtotal = new BigDecimal(subtotalStr);
        BigDecimal expectedTax = new BigDecimal(expectedTaxStr);
        BigDecimal expectedTotal = subtotal.add(expectedTax).setScale(SCALE, RoundingMode.HALF_UP);


        ShoppingCart cart = new ShoppingCart(SHOPPING_CART_ID);
        cart.addOrMergeItems(Product.CHEERIOS, 1, subtotal);

        // When
        Map<String, BigDecimal> totals = cartCalculationService.calculateCartTotals(cart);

        // Then
        assertEquals(totals.size(),3);
        assertEquals(subtotal, totals.get("subtotal"));
        assertEquals(expectedTax.setScale(SCALE, RoundingMode.HALF_UP), totals.get("taxPayable"));
        assertEquals(expectedTotal.setScale(SCALE, RoundingMode.HALF_UP), totals.get("totalPayable"));
    }

    @Test
    void givenShoppingCartWithHighPrecisionSubtotal_whenCalculateCartTotals_thenPreservesSubtotalPrecisionButScalesTaxAndTotal() {
        // Given
        BigDecimal preciseSubtotal = new BigDecimal("123.456789");
        ShoppingCart cart = new ShoppingCart(SHOPPING_CART_ID);
        cart.addOrMergeItems(Product.WEETABIX, 1, preciseSubtotal);

        // When
        Map<String, BigDecimal> totals = cartCalculationService.calculateCartTotals(cart);

        // Then
        BigDecimal expectedTax = preciseSubtotal.multiply(TAX_RATE).divide(
                                    BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
                                        .setScale(2, RoundingMode.HALF_UP);
        BigDecimal expectedTotal = preciseSubtotal.add(expectedTax).setScale(SCALE, RoundingMode.HALF_UP);

        assertEquals(totals.size(),3);
        assertEquals(preciseSubtotal, totals.get("subtotal"));
        assertEquals(expectedTax, totals.get("taxPayable"));
        assertEquals(expectedTotal.setScale(SCALE, RoundingMode.HALF_UP), totals.get("totalPayable"));
    }
}
