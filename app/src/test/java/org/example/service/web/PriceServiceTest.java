package org.example.service.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.Mockito;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;


class PriceServiceTest {

    private static MockWebServer mockWebServer;
    private static ObjectMapper objectMapper;
    private PriceService priceService;


    @BeforeAll
    static void startMockServer() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        objectMapper = new ObjectMapper();
    }

    @BeforeEach
    void setUp() {
        String baseUrl = mockWebServer.url("/").toString(); // dynamic mock server base URL
        RestClient restClient = RestClient.builder()
                .messageConverters(httpMessageConverters ->
                        httpMessageConverters.add(new MappingJackson2HttpMessageConverter(objectMapper))).build();
        priceService = new PriceService(restClient, baseUrl, "/test-data-price/{product}.json");
    }


    @Test
    void givenValidProduct_whenGetProductPrice_thenReturnPrice() {

        // Mock HTTP response
        mockWebServer.enqueue(
                new MockResponse()
                        .setBody("{\"title\": \"cheerios\",\"price\": 8.43}")
                        .addHeader("Content-Type", "application/json")
        );

        BigDecimal price = priceService.getProductPrice("cheerios".toLowerCase());

        assertEquals(BigDecimal.valueOf(8.43), price);
    }


    @ParameterizedTest
    @NullAndEmptySource
    void givenNullOrEmptyProductName_whenGetProductPrice_thenThrowIllegalArgumentException(String productName) {
        assertThatThrownBy(() -> priceService.getProductPrice(productName))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givenNullJsonResponse_whenGetProductPrice_thenThrowRuntimeException() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody("")
        );

        assertThatThrownBy(() -> priceService.getProductPrice("cheerios"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("received JsonResponse is null or price is missing");
    }


    @Test
    void givenJsonMissingPrice_whenGetProductPrice_thenThrowException() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setBody("{\"title\": \"cheerios\"}")
                        .addHeader("Content-Type", "application/json")
        );

        assertThatThrownBy(() -> priceService.getProductPrice("cheerios"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("received JsonResponse is null or price is missing");
    }

    @Test
    void givenProductNotFound_whenGetProductPrice_thenThrowException() {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404)
                .setBody("{\"error\":\"not found\"}")
                .addHeader("Content-Type", "application/json"));

        assertThatThrownBy(() -> priceService.getProductPrice("unknown-product"))
                .isInstanceOf(HttpClientErrorException.class);
    }

    @Test
    void givenServerError_whenGetProductPrice_thenThrowServerException() {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(503)
                .setBody("{\"error\":\"something broke\"}")
                .addHeader("Content-Type", "application/json"));

        assertThatThrownBy(() -> priceService.getProductPrice("cheerios"))
                .isInstanceOf(HttpServerErrorException.class);
    }

    @AfterAll
    static void tearDown() throws IOException {
        mockWebServer.shutdown();
    }
}