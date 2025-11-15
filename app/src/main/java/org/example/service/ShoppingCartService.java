package org.example.service;


import com.google.common.base.Strings;
import org.example.controller.ShoppingCartResponse;
import org.example.model.ShoppingCart;
import org.example.service.web.PriceService;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;

@Service
public class ShoppingCartService {

    private final PriceService priceService;
    private final CartCalculationService cartCalculationService;

    public ShoppingCartService(PriceService itemPriceClient, CartCalculationService cartCalculationService) {
        this.priceService = itemPriceClient;
        this.cartCalculationService = cartCalculationService;
    }

    public ShoppingCartResponse addProduct(String shoppingCartId, String productName, int quantity){

        if (Strings.isNullOrEmpty(productName)) {
            throw new IllegalArgumentException(
                    String.format("Invalid input: productName='%s'", productName)
            );
        }

        BigDecimal unitPrice = priceService.getProductPrice(productName);
        ShoppingCart shoppingCart = ShoppingCartRegistry.registerShoppingCart(shoppingCartId);
        shoppingCart.addOrMergeItems(productName, quantity, unitPrice);
        return getCartState(shoppingCart);
    }

    public ShoppingCartResponse getCartState(ShoppingCart shoppingCart) {
        Map<String, BigDecimal> calculatedTotals = cartCalculationService.calculateCartTotals(shoppingCart);

        return new ShoppingCartResponse(calculatedTotals.get("subtotal"),
                calculatedTotals.get("taxPayable"),
                calculatedTotals.get("totalPayable"),
                shoppingCart.getCartItems().values().stream().toList());
    }
}
