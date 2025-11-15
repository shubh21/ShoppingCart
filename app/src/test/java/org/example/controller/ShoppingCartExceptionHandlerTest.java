package org.example.controller;


import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartExceptionHandlerTest {

    private final ShoppingCartExceptionHandler shoppingCartExceptionHandler = new ShoppingCartExceptionHandler();

    @Test
    void givenBadRequestException_whenHandleBadRequest_thenReturnBadRequestProblemDetail() {
        BadRequestException ex = new BadRequestException("Missing product name");

        ResponseEntity<ProblemDetail> response = shoppingCartExceptionHandler.handleBadRequest(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid request parameters", response.getBody().getTitle());
        assertEquals("Input error:Missing product name", response.getBody().getDetail());
    }

    @Test
    void givenIllegalArgumentException_whenHandleIllegalArgument_thenReturnBadRequestProblemDetail() {
        IllegalArgumentException ex = new IllegalArgumentException("unit price for an item can not go below zero or be null");

        ResponseEntity<ProblemDetail> response = shoppingCartExceptionHandler.handleIllegalArgument(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid parameter", response.getBody().getTitle());
        assertEquals("Parameter error:".concat(ex.getMessage()), response.getBody().getDetail());
    }

    @Test
    void givenHttpClientErrorException_whenHandleRestClientErrors_thenReturnCorrectStatusAndMessage() {

        HttpClientErrorException ex = HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", null, null, null);

        ResponseEntity<ProblemDetail> response =
                shoppingCartExceptionHandler.handleRestClientErrors(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("External Price Service Failure", response.getBody().getTitle());
        assertNotNull(response.getBody().getDetail());
        assertTrue(response.getBody().getDetail().contains("Downstream API returned"));
    }

    @Test
    void givenHttpServerErrorException_whenHandleRestClientErrors_thenReturnCorrectStatusAndMessage() {

        HttpServerErrorException ex = HttpServerErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", null, null, null);

        ResponseEntity<ProblemDetail> response =
                shoppingCartExceptionHandler.handleRestClientErrors(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("External Price Service Failure", response.getBody().getTitle());
        assertNotNull(response.getBody().getDetail());
        assertTrue(response.getBody().getDetail().contains("Downstream API returned"));
    }

    @Test
    void givenGenericException_whenHandleAll_thenReturn500ProblemDetail() {
        Exception ex = new Exception("Something broke");

        ResponseEntity<ProblemDetail> response =
                shoppingCartExceptionHandler.handleAll(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal Server Error", response.getBody().getTitle());
        assertEquals("Something broke", response.getBody().getDetail());
    }
}

