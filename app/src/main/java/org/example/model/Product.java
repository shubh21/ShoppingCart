package org.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Product {
    CHEERIOS("cheerios"),
    CORNFLAKES("cornflakes"),
    FROSTIES("frosties"),
    SHREDDIES("shreddies"),
    WEETABIX("weetabix");

    private final String productName;

    Product(String productName){
        this.productName = productName;
    }

    @JsonValue
    public String getProductName(){
        return this.productName;
    }

    @JsonCreator
    public static Product fromValue(String name){
        name = name.trim();
        for(Product s:values()){
            if(s.productName.equalsIgnoreCase(name)) {
                return s;
            }
        }

        throw new IllegalArgumentException(String.format("Invalid product name %s",name));
    }

}
