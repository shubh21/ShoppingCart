package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.CartItem;
import org.example.model.ShoppingCart;
import org.example.service.ShoppingCartRegistry;
import org.example.service.ShoppingCartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartControllerTest {

    private static final String DEFAULT_SHOPPING_CART_ID = "my-default-shopping-cart";

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private ShoppingCartService shoppingCartService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    ShoppingCartController shoppingCartController ;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(shoppingCartController).build();
    }


    @Test
    void givenValidRequest_whenAddProduct_thenReturnAccepted() throws Exception {
        String shoppingCartId = UUID.randomUUID().toString();
        String productName = "cheerios";
        BigDecimal unitPrice = BigDecimal.TEN;
        ShoppingCartAddRequest request =
                new ShoppingCartAddRequest("cheerios", 2, shoppingCartId );

        ShoppingCartResponse mockResponse =
                new ShoppingCartResponse(
                        unitPrice,
                        new BigDecimal("1.00"),
                        new BigDecimal("11.00"),
                        List.of(new CartItem(productName,2, BigDecimal.TEN))
                );

        when(shoppingCartService.addProduct(shoppingCartId, productName, 2))
                .thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/shopping-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.subtotal").value(unitPrice))
                .andExpect(jsonPath("$.taxPayable").value(1.00))
                .andExpect(jsonPath("$.totalPayable").value(11.00))
                .andExpect(jsonPath("$.cartItems", hasSize(1))) // verify list size
                .andExpect(jsonPath("$.cartItems[0].productName").value("cheerios"))
                .andExpect(jsonPath("$.cartItems[0].quantity").value(2))
                .andExpect(jsonPath("$.cartItems[0].unitPrice").value(10.00));

        verify(shoppingCartService).addProduct(shoppingCartId, productName, 2);
    }

    @Test
    void givenMissingShoppingCartId_whenPostProduct_thenDefaultIdIsUsed() throws Exception {
        String productName = "cornflakes";
        ShoppingCartAddRequest request = new ShoppingCartAddRequest(productName, 1, null);

        ShoppingCartResponse mockResponse = new ShoppingCartResponse(
                new BigDecimal("10.00"),
                new BigDecimal("1.25"),
                new BigDecimal("11.25"),
                List.of(new CartItem(productName, 1, new BigDecimal("10.00")))
        );

        when(shoppingCartService.addProduct(DEFAULT_SHOPPING_CART_ID, productName, 1))
                .thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/shopping-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.subtotal").value(10.00))
                .andExpect(jsonPath("$.taxPayable").value(1.25))
                .andExpect(jsonPath("$.totalPayable").value(11.25))
                .andExpect(jsonPath("$.cartItems", hasSize(1)))
                .andExpect(jsonPath("$.cartItems[0].productName").value(productName))
                .andExpect(jsonPath("$.cartItems[0].quantity").value(1))
                .andExpect(jsonPath("$.cartItems[0].unitPrice").value(10.00));


        verify(shoppingCartService)
                .addProduct(DEFAULT_SHOPPING_CART_ID, productName, 1);
    }

    @Test
    void givenCartId_whenGetShoppingCart_thenReturnOkResponse() throws Exception {
        String shoppingCartId = UUID.randomUUID().toString();
        ShoppingCartResponse mockResponse = new ShoppingCartResponse(
                new BigDecimal("20.00"),
                new BigDecimal("2.00"),
                new BigDecimal("22.00"),
                List.of(new CartItem("cheerios", 1, new BigDecimal("20.00"))) // empty list
        );


        ShoppingCart shoppingCart = ShoppingCartRegistry.registerShoppingCart(shoppingCartId);
        when(shoppingCartService.getCartState(shoppingCart))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/shopping-cart")
                        .param("shoppingCartId", shoppingCartId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(20.00))
                .andExpect(jsonPath("$.taxPayable").value(2.00))
                .andExpect(jsonPath("$.totalPayable").value(22.00))
                .andExpect(jsonPath("$.cartItems", hasSize(1)))
                .andExpect(jsonPath("$.cartItems[0].productName").value("cheerios"))
                .andExpect(jsonPath("$.cartItems[0].quantity").value(1))
                .andExpect(jsonPath("$.cartItems[0].unitPrice").value(20.00));

        verify(shoppingCartService).getCartState(shoppingCart);
    }


    @Test
    void givenMissingCartId_whenGetShoppingCart_thenDefaultIdIsUsed() throws Exception {

        ShoppingCartResponse mockResponse =
                new ShoppingCartResponse(
                        new BigDecimal("5.00"),
                        new BigDecimal("0.50"),
                        new BigDecimal("5.50"),
                        List.of(new CartItem("cheerios", 1, new BigDecimal("5.00")))
                );

        ShoppingCart shoppingCart = ShoppingCartRegistry.registerShoppingCart(DEFAULT_SHOPPING_CART_ID);
        when(shoppingCartService.getCartState(shoppingCart))
                .thenReturn(mockResponse);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/shopping-cart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(5.00))
                .andExpect(jsonPath("$.taxPayable").value(0.50))
                .andExpect(jsonPath("$.totalPayable").value(5.50))
                .andExpect(jsonPath("$.cartItems", hasSize(1)))
                .andExpect(jsonPath("$.cartItems[0].productName").value("cheerios"))
                .andExpect(jsonPath("$.cartItems[0].quantity").value(1))
                .andExpect(jsonPath("$.cartItems[0].unitPrice").value(5.00));


        verify(shoppingCartService).getCartState(shoppingCart);
    }



}
