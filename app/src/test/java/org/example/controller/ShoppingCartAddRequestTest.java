package org.example.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.example.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartAddRequestTest{

    private static Validator validator;

    @BeforeEach
    void setup(){
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void givenValidParameters_whenCreateValidRequest_thenValidShoppingCartAddRequestShouldCreate() {
        // Given
        Product productName = Product.CORNFLAKES;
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
    void givenNullOrEmptyProductName_whenCrateShoppingCartAddRequest_thenCreateRequestShouldThrowException(String productName) {

        assertThatThrownBy(() -> new ShoppingCartAddRequest(Product.fromValue(productName),1, "cart-123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(String.format("Invalid product name %s",productName));
    }


    @Test
    void givenProductNameIsBlankOnly_whenCrateShoppingCartAddRequest_thenCreateRequestShouldThrowException() {
        assertThatThrownBy(() -> new ShoppingCartAddRequest(Product.fromValue(" "),1, "cart-123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(String.format("Invalid product name %s"," "));
    }

    @Test
    void givenNegativeQuantity_whenCreateShoppingCartAddRequest_thenValidShoppingCartAddRequestShouldCreate() {
        // Given: quantity has no validation, so negative is allowed
        String shoppingCartId = "cart-123";
        ShoppingCartAddRequest request = new ShoppingCartAddRequest(Product.WEETABIX, -5, shoppingCartId);

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
        assertEquals(-5, request.quantity());
        assertEquals(Product.WEETABIX, request.productName());
        assertEquals(shoppingCartId, request.shoppingCartId());

    }

    @Test
    void givenZeroQuantity_whenCreateShoppingCartAddRequest_thenShoppingCartAddRequestShouldFail() {
        // Given
        ShoppingCartAddRequest request =
                new ShoppingCartAddRequest(Product.CHEERIOS, 0, "cart-123");

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        // Then
        assertEquals(1, violations.size());
        ConstraintViolation<ShoppingCartAddRequest> violation = violations.iterator().next();

        assertEquals("Quantity can not be Zero/0", violation.getMessage());
    }

    @Test
    void givenNullShoppingCartId_whenCreateShoppingCartAddRequest_thenShoppingCartAddRequestShouldCreate() {
        // Given
        int quantity = 1;
        ShoppingCartAddRequest request = new ShoppingCartAddRequest(Product.CHEERIOS, quantity, null);

        // When
        Set<ConstraintViolation<ShoppingCartAddRequest>> violations = validator.validate(request);

        // Then: No failures
        assertTrue(violations.isEmpty());
        assertNull(request.shoppingCartId());
        assertEquals(quantity, request.quantity());
        assertEquals(Product.CHEERIOS, request.productName());
    }

}
