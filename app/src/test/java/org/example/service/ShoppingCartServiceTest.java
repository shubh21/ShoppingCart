package org.example.service;

import org.example.controller.ShoppingCartResponse;
import org.example.model.Product;
import org.example.model.ShoppingCart;
import org.example.service.web.PriceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartServiceTest {

    private static final String SHOPPING_CART_ID = "my-default-shopping-cart";
    private static final Product PRODUCT_NAME = Product.WEETABIX;

    @Mock
    private PriceService priceService;

    @Mock
    private CartCalculationService cartCalculationService;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    private ShoppingCart shoppingCart;

    @BeforeEach
    void setup() {
        priceService = mock(PriceService.class);
        cartCalculationService = mock(CartCalculationService.class);
        shoppingCartService = new ShoppingCartService(priceService, cartCalculationService);

        shoppingCart = ShoppingCartRegistry.registerOrFetchExistingShoppingCart(SHOPPING_CART_ID);
    }

    @Test
    void givenExistingItem_whenAddProduct_thenQuantitiesMerged() {
        // Given
        shoppingCart.addOrMergeItems(PRODUCT_NAME, 1, BigDecimal.valueOf(1));

        when(priceService.getProductPrice(PRODUCT_NAME))
                .thenReturn(BigDecimal.valueOf(1));

        Map<String, BigDecimal> mockTotals = Map.of(
                "subtotal", BigDecimal.valueOf(3),
                "taxPayable", BigDecimal.valueOf(0.30),
                "totalPayable", BigDecimal.valueOf(3.30)
        );
        when(cartCalculationService.calculateCartTotals(shoppingCart)).thenReturn(mockTotals);

        // When
        ShoppingCartResponse response =
                shoppingCartService.addProduct(SHOPPING_CART_ID, PRODUCT_NAME, 2);

        // Then
        assertEquals(3, response.cartItems().get(0).getQuantity());
        verify(priceService).getProductPrice(PRODUCT_NAME);
        verify(cartCalculationService).calculateCartTotals(shoppingCart);
    }

    @Test
    void givenNonEmptyCart_whenGetCartState_thenCorrectTotalsReturned() {

        // given
        shoppingCart.addOrMergeItems(PRODUCT_NAME, 1, BigDecimal.valueOf(3));

        Map<String, BigDecimal> totals = Map.of(
                "subtotal", BigDecimal.valueOf(3),
                "taxPayable", BigDecimal.valueOf(0.30),
                "totalPayable", BigDecimal.valueOf(3.30)
        );
        when(cartCalculationService.calculateCartTotals(shoppingCart))
                .thenReturn(totals);

        // when
        ShoppingCartResponse response =
                shoppingCartService.getCartState(shoppingCart.getCartId());

        // then
        assertEquals(BigDecimal.valueOf(3), response.subtotal());
        assertEquals(BigDecimal.valueOf(0.30), response.taxPayable());
        assertEquals(BigDecimal.valueOf(3.30), response.totalPayable());
        verify(cartCalculationService).calculateCartTotals(shoppingCart);
        verifyNoInteractions(priceService);
    }

    @Test
    void givenEmptyCart_whenGetCartState_thenZeroTotalsReturned() {
        // given
        Map<String, BigDecimal> totals = Map.of(
                "subtotal", BigDecimal.ZERO,
                "taxPayable", BigDecimal.ZERO,
                "totalPayable", BigDecimal.ZERO
        );
        when(cartCalculationService.calculateCartTotals(shoppingCart))
                .thenReturn(totals);

        // when
        ShoppingCartResponse response =
                shoppingCartService.getCartState(SHOPPING_CART_ID);

        // then
        assertEquals(BigDecimal.ZERO, response.subtotal());
        assertEquals(BigDecimal.ZERO, response.taxPayable());
        assertEquals(BigDecimal.ZERO, response.totalPayable());
        verify(cartCalculationService).calculateCartTotals(shoppingCart);
        verifyNoInteractions(priceService);
    }

}
