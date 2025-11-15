package org.example.service;

import org.example.model.ShoppingCart;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
public class CartCalculationService {

    private final BigDecimal taxRate;
    private  final int scale;

    public CartCalculationService(BigDecimal taxRate, int scale) {
        this.taxRate = taxRate;
        this.scale = scale;
    }

    private BigDecimal subTotal(ShoppingCart shoppingCart){

        return shoppingCart.getCartItems().values().stream()
                .map(cartItem ->
                        cartItem.getUnitPrice()
                                .multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal taxPayable(BigDecimal subtotal){
        return subtotal.multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal totalPayable(BigDecimal subtotal, BigDecimal taxPayable){
        return subtotal.add(taxPayable).setScale(scale, RoundingMode.HALF_UP);
    }

    public Map<String, BigDecimal> calculateCartTotals(ShoppingCart shoppingCart) {
        BigDecimal subtotal = subTotal(shoppingCart);
        BigDecimal taxPayable = taxPayable(subtotal);

        return Map.of("subtotal", subtotal,
                "taxPayable", taxPayable,
                "totalPayable", totalPayable(subtotal,taxPayable));
    }
}
