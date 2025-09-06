# ShopSphere API Documentation

## Authentication Endpoints

### POST /api/auth/login
Login with username and password to receive JWT token.

**Request Body:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Response:**
```json
{
  "token": "string",
  "type": "Bearer",
  "username": "string",
  "email": "string",
  "roles": ["ROLE_USER"]
}
```

### POST /api/auth/register
Register a new user account.

**Request Body:**
```json
{
  "username": "string",
  "email": "string",
  "firstName": "string",
  "lastName": "string",
  "password": "string",
  "confirmPassword": "string"
}
```

## Product Endpoints

### GET /api/products
Get paginated list of products.

**Parameters:**
- page: Page number (default: 0)
- size: Page size (default: 20)
- sort: Sort criteria

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Product Name",
      "price": 99.99,
      "description": "Product description",
      "sku": "PROD-001",
      "stockQuantity": 100,
      "category": {
        "id": 1,
        "name": "Category Name"
      }
    }
  ],
  "totalElements": 100,
  "totalPages": 5,
  "size": 20,
  "number": 0
}
```

### GET /api/products/{id}
Get product by ID.

### POST /api/products (Admin only)
Create new product.

### PUT /api/products/{id} (Admin only)
Update existing product.

### DELETE /api/products/{id} (Admin only)
Delete product.

## Order Endpoints

### GET /api/orders (Authenticated)
Get user's orders.

### POST /api/orders (Authenticated)
Create new order.

### GET /api/orders/{id} (Authenticated)
Get order details.

## Cart Endpoints

### GET /api/cart (Authenticated)
Get user's cart.

### POST /api/cart/items (Authenticated)
Add item to cart.

### PUT /api/cart/items/{id} (Authenticated)
Update cart item quantity.

### DELETE /api/cart/items/{id} (Authenticated)
Remove item from cart.

## Error Responses

All endpoints may return error responses in the following format:

```json
{
  "success": false,
  "message": "Error description",
  "timestamp": "2025-09-05T10:30:00Z"
}
```

## Status Codes

- 200: Success
- 201: Created
- 400: Bad Request
- 401: Unauthorized
- 403: Forbidden
- 404: Not Found
- 500: Internal Server Error
