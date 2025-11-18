package org.example.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductTest {

    @Test
    void givenProductEnumInstance_whenGetProductNameIsCalled_thenReturnProductNameValue(){
        assertEquals(Product.FROSTIES.getProductName(), "frosties");
    }

    @Test
    void givenProductName_whenFromValueIsCalled_thenReturnProductEnumConstant(){
        assertEquals(Product.fromValue("cheerios"), Product.CHEERIOS );
    }

    @ParameterizedTest
    @NullAndEmptySource
    void givenNullOrEmptyProductName_whenFromValueIsCalled_thenThrowException(String productName){

        assertThatThrownBy(() -> Product.fromValue(productName))
                .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage(String.format("Invalid product name %s",productName));
    }

    @Test
    void givenInvalidConstantName_whenFromValueIsCalled_thenThrowException(){

        assertThatThrownBy(() -> Product.fromValue("test"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(String.format("Invalid product name %s","test"));
    }
}