package org.example.service;

import org.example.model.ShoppingCart;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartRegistryTest {

    private static final String SHOPPING_CART_ID = UUID.randomUUID().toString();

    @Test
    void givenCartId_whenRegisterShoppingCart_thenReturnsNewShoppingCartWithId() {

        // When
        ShoppingCart shoppingCart = ShoppingCartRegistry.registerShoppingCart(SHOPPING_CART_ID);

        // Then
        assertNotNull(shoppingCart);
        assertEquals(SHOPPING_CART_ID, shoppingCart.getCartId());
    }

    @Test
    void givenExistingCartId_whenRegisterShoppingCart_thenReturnsSameInstance() {
        // Given
        ShoppingCart firstCart = ShoppingCartRegistry.registerShoppingCart(SHOPPING_CART_ID);

        // When
        ShoppingCart secondCart = ShoppingCartRegistry.registerShoppingCart(SHOPPING_CART_ID);

        // Then
        assertSame(firstCart, secondCart); // Same instance
        assertEquals(SHOPPING_CART_ID, secondCart.getCartId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void givenNullCartId_whenRegisterShoppingCart_thenReturnsNewShoppingCartWithGeneratedUuid(String cartId) {
        // When
        ShoppingCart cart = ShoppingCartRegistry.registerShoppingCart(cartId);

        // Then
        assertNotNull(cart);
        String generatedId = cart.getCartId();
        assertNotNull(generatedId);
        assertNotEquals(cartId, generatedId);
    }
}
