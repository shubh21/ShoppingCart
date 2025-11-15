package org.example.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.controller.ShoppingCartController;
import org.example.service.CartCalculationService;
import org.example.service.ShoppingCartService;
import org.example.service.web.PriceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Configuration
public class ShoppingCartBeanConfiguration {


    @Bean
    ObjectMapper objectMapper(){
        return new ObjectMapper();
    }


    @Bean
    RestClient restClient(ObjectMapper objectMapper){
        return  RestClient.builder()
                .messageConverters(httpMessageConverters ->
                        httpMessageConverters.add(new MappingJackson2HttpMessageConverter(objectMapper))).build();

    }

    @Bean
    PriceService priceService(RestClient restClient,
                                        @Value("${shoppingCart.priceApi.baseUrl}")String priceApiBaseUrl,
                                        @Value("${shoppingCart.priceApi.endPoint}")String productPriceEndpoint){
        return new PriceService(restClient, priceApiBaseUrl, productPriceEndpoint);
    }

    @Bean
    CartCalculationService cartCalculationService(@Value("${shoppingCart.calculation.taxPayable-rate:12.5}") BigDecimal taxRate,
                                                  @Value("${shoppingCart.calculation.scale:2}") int scale){
        return new CartCalculationService(taxRate, scale);
    }


    @Bean
    ShoppingCartService shoppingCartService(PriceService itemPriceClient,
                                                   CartCalculationService cartCalculationService){
        return new ShoppingCartService(itemPriceClient, cartCalculationService);
    }

    @Bean
    ShoppingCartController shoppingCartController(ShoppingCartService shoppingCartService ){
        return new ShoppingCartController(shoppingCartService);
    }
}
