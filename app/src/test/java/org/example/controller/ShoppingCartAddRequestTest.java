package org.example.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartAddRequestTest{

    private static Validator validator;
    private final static String PRODUCT_ERROR_MSG = "Product name cannot be blank";


    @BeforeEach
    void setup(){
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void givenValidParameters_whenCreateValidRequest_thenValidShoppingCartAddRequestShouldCreate() {
        // Given
        String productName = "cheerios";
        int validQuantity = 2;
        String validCartId = "cart-123";

        // When
        ShoppingCartAddRequest request = new ShoppingCartAddRequest(productName, validQuantity, validCartId);
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        // Then
        assertEquals(productName, request.productName());
        assertEquals(validQuantity, request.quantity());
        assertEquals(validCartId, request.shoppingCartId());
        assertTrue(violations.isEmpty());

    }

    @NullAndEmptySource
    @ParameterizedTest
    void givenNullOrEmptyProductName_whenCrateShoppingCartAddRequest_thenShoppingCartAddRequestShouldFail(String productName) {
        // Given
        ShoppingCartAddRequest request = new ShoppingCartAddRequest(productName, 1, "cart-123");

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        // Then
        assertEquals(violations.size(), 1);
        ConstraintViolation<ShoppingCartAddRequest> violation = violations.iterator().next();
        assertEquals(PRODUCT_ERROR_MSG, violation.getMessage());
        assertEquals("productName", violation.getPropertyPath().toString());
    }


    @Test
    void givenProductNameIsBlankOnly_whenCrateShoppingCartAddRequest_thenShoppingCartAddRequestShouldFail() {
        // Given
        ShoppingCartAddRequest request = new ShoppingCartAddRequest("   ", 1, "cart-123");

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        // Then
        assertEquals(violations.size(),1);
        ConstraintViolation<ShoppingCartAddRequest> violation = violations.iterator().next();
        assertEquals(PRODUCT_ERROR_MSG, violation.getMessage());
        assertEquals("productName", violation.getPropertyPath().toString());
    }

    @Test
    void givenNegativeQuantity_whenCreateShoppingCartAddRequest_thenValidShoppingCartAddRequestShouldCreate() {
        // Given: quantity has no validation, so negative is allowed
        String shoppingCartId = "cart-123";
        String productName = "weetabix";
        ShoppingCartAddRequest request = new ShoppingCartAddRequest(productName, -5, shoppingCartId);

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
        assertEquals(-5, request.quantity());
        assertEquals(productName, request.productName());
        assertEquals(shoppingCartId, request.shoppingCartId());

    }

    @Test
    void givenZeroQuantity_whenCreateShoppingCartAddRequest_thenShoppingCartAddRequestShouldFail() {
        // Given
        ShoppingCartAddRequest request =
                new ShoppingCartAddRequest("cheerios", 0, "cart-123");

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<ShoppingCartAddRequest> violation = violations.iterator().next();

        assertEquals("Quantity cannot be zero", violation.getMessage());
    }

    @Test
    void givenNullShoppingCartId_whenCreateShoppingCartAddRequest_thenShoppingCartAddRequestShouldCreate() {
        // Given
        int quantity = 1;
        String productName = "cheerios";
        ShoppingCartAddRequest request = new ShoppingCartAddRequest(productName, quantity, null);

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        // Then: No failures
        assertTrue(violations.isEmpty());
        assertNull(request.shoppingCartId());
        assertEquals(quantity, request.quantity());
        assertEquals(productName, request.productName());
    }

}
