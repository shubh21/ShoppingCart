package org.example.controller;

import com.google.common.base.Strings;
import jakarta.validation.Valid;
import org.example.service.ShoppingCartRegistry;
import org.example.service.ShoppingCartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/shopping-cart")
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;
    private final String defaultShoppingCartId = "my-default-shopping-cart";

    public ShoppingCartController(ShoppingCartService shoppingCartService){
        this.shoppingCartService = shoppingCartService;
    }

    @PostMapping
    public ResponseEntity<ShoppingCartResponse> product(@Valid @RequestBody ShoppingCartAddRequest shoppingCartAddRequest){
        return new ResponseEntity<>
                (shoppingCartService
                        .addProduct(Strings.isNullOrEmpty(shoppingCartAddRequest.shoppingCartId())
                                        ? defaultShoppingCartId: shoppingCartAddRequest.shoppingCartId(),
                        shoppingCartAddRequest.productName(),
                        shoppingCartAddRequest.quantity()
                ), HttpStatus.ACCEPTED);
    }

    @GetMapping
    public ResponseEntity<ShoppingCartResponse> shoppingCart(@RequestParam(value = "shoppingCartId", required = false) String shoppingCartId){
        return new ResponseEntity<>
                (shoppingCartService.getCartState(ShoppingCartRegistry
                        .registerShoppingCart(Strings.isNullOrEmpty(shoppingCartId)?defaultShoppingCartId:shoppingCartId)),
                        HttpStatus.OK);
    }
}
