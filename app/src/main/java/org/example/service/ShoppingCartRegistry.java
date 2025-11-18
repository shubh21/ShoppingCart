package org.example.service;

import com.google.common.base.Strings;
import org.example.model.ShoppingCart;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ShoppingCartRegistry {

    private ShoppingCartRegistry(){

    }

    private static final Map<String, ShoppingCart> SHOPPING_CART_MAP = new ConcurrentHashMap<>();

    public static ShoppingCart registerOrFetchExistingShoppingCart(String shoppingCartId){

        if(Strings.isNullOrEmpty(shoppingCartId)){
            shoppingCartId = "my-default-shopping-cart";
        }

        return SHOPPING_CART_MAP.computeIfAbsent(shoppingCartId, ShoppingCart::new);
    }

    public static ShoppingCart getShoppingCart(String shoppingCartId){
        if(Strings.isNullOrEmpty(shoppingCartId)){
            shoppingCartId = "my-default-shopping-cart";
        }

        return SHOPPING_CART_MAP.get(shoppingCartId);
    }
}
