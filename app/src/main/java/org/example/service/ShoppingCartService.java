package org.example.service;


import org.example.controller.ShoppingCartResponse;
import org.example.model.Product;
import org.example.model.ShoppingCart;
import org.example.service.web.PriceService;

import java.math.BigDecimal;
import java.util.Map;

public class ShoppingCartService {

    private final PriceService priceService;
    private final CartCalculationService cartCalculationService;

    public ShoppingCartService(PriceService itemPriceClient, CartCalculationService cartCalculationService) {
        this.priceService = itemPriceClient;
        this.cartCalculationService = cartCalculationService;
    }

    public ShoppingCartResponse addProduct(String shoppingCartId, Product productName, int quantity){

        BigDecimal unitPrice = priceService.getProductPrice(productName);
        ShoppingCart shoppingCart = getShoppingCart(shoppingCartId);
        shoppingCart.addOrMergeItems(productName, quantity, unitPrice);
        return getCartState(shoppingCart.getCartId());
    }

    public ShoppingCartResponse getCartState(String shoppingCartId) {
        ShoppingCart shoppingCart = getShoppingCart(shoppingCartId);
        Map<String, BigDecimal> calculatedTotals = cartCalculationService.calculateCartTotals(shoppingCart);

        return new ShoppingCartResponse(calculatedTotals.get("subtotal"),
                calculatedTotals.get("taxPayable"),
                calculatedTotals.get("totalPayable"),
                shoppingCart.getCartItems().values().stream().toList());
    }


    private ShoppingCart getShoppingCart(String shoppingCartId){
        return ShoppingCartRegistry.registerOrFetchExistingShoppingCart(shoppingCartId);
    }
}
