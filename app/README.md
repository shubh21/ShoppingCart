Here are the sample request and response

# 1. Add Product to Shopping Cart

Use this endpoint to add or merge a product into a shopping cart.  
If `shoppingCartId` is omitted, the backend uses the default cart ID:  
`my-default-shopping-cart`

### **cURL Example**

```bash
curl --request POST \
  --url http://locahost:8080/api/v1/shopping-cart \
  --header 'Content-Type: application/json' \
  --data '{
    "productName": "cornflakes",
    "quantity": 1
  }'
```

### **cURL Example With Optional Request Parameter**

```bash
curl --request POST \
  --url http://locahost:8080/api/v1/shopping-cart \
  --header 'Content-Type: application/json' \
  --data '{
    "productName": "cornflakes",
    "quantity": 1,
    "shoppingCartId": "cart-123"
  }'
```

### **Expected Response**

````
{
  "subtotal": 6.00,
  "taxPayable": 0.60,
  "totalPayable": 6.60,
  "cartItems": [
    {
      "productName": "cornflakes",
      "quantity": 1,
      "unitPrice": 6.00
    }
  ]
}
````

# 2. Get Cart State (snapshot of shopping cart)

### **cURL Example**
````
curl --request GET \
  --url http://localhost:9090/api/v1/shopping-cart
````

### **cURL Example With Optional Request Parameter**
````
curl --request GET \
  --url 'http://localhost:9090/api/v1/shopping-cart?shoppingCartId=cart-124'
````

### **Expected Response**
````
{
  "subtotal": 6.00,
  "taxPayable": 0.60,
  "totalPayable": 6.60,
  "cartItems": [
    {
      "productName": "cornflakes",
      "quantity": 1,
      "unitPrice": 6.00
    }
  ]
}
````

## FAQ

### **Q: Why Shopping Cart Id (shoppingCartId) is being passed around as parameter
Although the initial requirements did not explicitly mention passing a shoppingCartId across requests, 
it became necessary for maintaining proper context, proper cart state with multiple add and get requests. 
Without using any kind of identifier, more than one request to add will be hard to club together. shoppingCartId acts as a logical container to do so.

### **Q: Why is default shoppingCartId is being used in application**
Since the project does not include a persistence layer (database, session store, or user management), the application needs a simple way to maintain a single shopping cart across requests.

Because of this limitation, using a default shoppingCartId became the most obvious and practical choice.



# Notes
AI-Assistance used
1. To reason about the code structure and to reason about using default shopping cart id to track multiple requests.
2. To debug build related issues, in defining build.gradle ( I am not aware about how to use gradle, so for any issue I came across, I used Google Gemini)
3. To fix issue related to mockMvc in controller tests.
4. To write README