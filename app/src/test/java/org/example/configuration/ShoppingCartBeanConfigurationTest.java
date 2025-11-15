package org.example.configuration;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.controller.ShoppingCartController;
import org.example.service.CartCalculationService;
import org.example.service.ShoppingCartService;
import org.example.service.web.PriceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class ShoppingCartBeanConfigurationTest {

    private final static String PRICE_API_BASEURL = "https://equalexperts.price.io/";
    private final static String PRICE_API_ENDPOINT = "/backend-take-home-test-data/product.json";
    private final static BigDecimal TAX_RATE = BigDecimal.valueOf(12.5);
    private final static int SCALE = 2;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private RestClient restClient;

    @Mock
    private PriceService priceService;

    @Mock
    private CartCalculationService cartCalculationService;

    @Mock
    private ShoppingCartService shoppingCartService;

    private ShoppingCartBeanConfiguration shoppingCartBeanConfiguration;

    @BeforeEach
    void setup(){
        shoppingCartBeanConfiguration = new ShoppingCartBeanConfiguration();
    }

    @Test
    void test_objectMapperBeanWiredCorrectly(){
        ObjectMapper instance = shoppingCartBeanConfiguration.objectMapper();
        assertNotNull(instance);
        assertInstanceOf(ObjectMapper.class, instance);

    }

    @Test
    void givenObjectMapperBean_checkRestClientWiredCorrectly(){
        RestClient instance =shoppingCartBeanConfiguration.restClient(objectMapper);
        assertNotNull(instance);
        assertInstanceOf(RestClient.class, instance);
    }

    @Test
    void givenRestClientBean_checkPriceServiceWiredCorrectly(){
        PriceService instance = shoppingCartBeanConfiguration.priceService(restClient, PRICE_API_BASEURL, PRICE_API_ENDPOINT);
        assertNotNull(instance);
        assertInstanceOf(PriceService.class, instance);
    }

    @Test
    void test_cartCalculationServiceWiredCorrectly(){
        CartCalculationService instance = shoppingCartBeanConfiguration.cartCalculationService(TAX_RATE, SCALE);
        assertNotNull(instance);
        assertInstanceOf(CartCalculationService.class, instance);
    }

    @Test
    void givenPriceServiceAndCartCalculationService_checkShoppingCartServiceIsWiredCorrectly(){
        ShoppingCartService instance = shoppingCartBeanConfiguration.shoppingCartService(priceService,cartCalculationService);
        assertNotNull(instance);
        assertInstanceOf(ShoppingCartService.class, instance);
    }

    @Test
    void givenShoppingCartService_checkShoppingCartControllerIsWiredCorrectly(){
        ShoppingCartController instance = shoppingCartBeanConfiguration.shoppingCartController(shoppingCartService);
        assertNotNull(instance);
        assertInstanceOf(ShoppingCartController.class, instance);
    }

}