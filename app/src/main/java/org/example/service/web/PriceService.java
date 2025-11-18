package org.example.service.web;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.model.Product;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Objects;

public class PriceService {

    private final RestClient restClient;
    private final String priceApiBaseUrl;
    private final String productPriceEndpoint;

    public PriceService(RestClient restClient, String priceApiBaseUrl, String productPriceEndpoint) {
        this.restClient = restClient;
        this.priceApiBaseUrl = priceApiBaseUrl;
        this.productPriceEndpoint = productPriceEndpoint;
    }

    public BigDecimal getProductPrice(Product product) {

        URI uri = UriComponentsBuilder.fromUriString(priceApiBaseUrl)
                .path(productPriceEndpoint)
                .buildAndExpand(product.getProductName().toLowerCase()).encode().toUri();

        JsonNode jsonResponse =  restClient.get().uri(uri)
                                    .retrieve()
                                    .body(JsonNode.class);


        if(Objects.isNull(jsonResponse) || Objects.isNull(jsonResponse.get("price"))){
            throw new RuntimeException("received JsonResponse is null or price is missing");
        }
        if(!jsonResponse.get("price").isNumber()){
            throw new RuntimeException("invalid price");
        }
        return jsonResponse.get("price").decimalValue();
    }
}
