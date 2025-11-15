package org.example.service.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.base.Strings;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Objects;

@Component
public class PriceService {

    private final RestClient restClient;
    private final String priceApiBaseUrl;
    private final String productPriceEndpoint;

    public PriceService(RestClient restClient, String priceApiBaseUrl, String productPriceEndpoint) {
        this.restClient = restClient;
        this.priceApiBaseUrl = priceApiBaseUrl;
        this.productPriceEndpoint = productPriceEndpoint;
    }

    public BigDecimal getProductPrice(String productName) {

        if(Strings.isNullOrEmpty(productName)){
            throw new IllegalArgumentException(String.format("Invalid product name :%s", productName));
        }


        URI uri = URI.create(priceApiBaseUrl.concat(productPriceEndpoint.replace("{product}", productName.toLowerCase())));

        JsonNode jsonResponse =  restClient.get().uri(uri)
                                    .retrieve()
                                    .body(JsonNode.class);


        if(Objects.isNull(jsonResponse) || Objects.isNull(jsonResponse.get("price"))){
            throw new RuntimeException("received JsonResponse is null or price is missing");
        }

        return jsonResponse.get("price").decimalValue();
    }
}
