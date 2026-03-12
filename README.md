# Order Management Service

A REST API for managing products and orders, built with Spring Boot 4.0.3 and Java 21.

## Tech Stack

- Spring Boot 4.0.3 (Web, JPA, Security, Validation)
- H2 in-memory database
- Lombok
- JUnit 5 / Mockito

## Prerequisites

- Java 21+

## Running the Application

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

## Authentication

All endpoints require HTTP Basic Auth.

| | Default |
|---|---------|
| Username | `admin` |
| Password | `password` |

Override via environment variables:

```bash
SECURITY_USER=myuser SECURITY_PASSWORD=mysecret ./mvnw spring-boot:run
```

## API Documentation (Swagger)

Swagger UI is available at `http://localhost:8080/swagger-ui.html` when the application is running. No authentication required to access the docs.

## Database Schema

The schema uses three tables with proper relational mappings:

```
products                 orders                  order_items
-----------              ---------               ------------
id (PK)                  id (PK)                 id (PK)
name (NOT NULL)          total_price (NOT NULL)   order_id (FK -> orders)
price (NOT NULL)         created_at (NOT NULL)    product_id (FK -> products)
                                                  quantity (NOT NULL)
                                                  unit_price (NOT NULL)
```

**Design decisions:**

- **`unit_price` on `order_items`**: Captures the product price at the time of the order. If the product price changes later, existing orders remain accurate.
- **`total_price` on `orders`**: Pre-calculated at order creation to avoid repeated computation on reads.
- **`created_at` on `orders`**: Set automatically via `@PrePersist` and marked `updatable = false`.
- **Cascade on order items**: `CascadeType.ALL` with `orphanRemoval = true` on the `Order.items` relationship, so order items are persisted and deleted with their parent order. No separate `OrderItemRepository` needed.
- **`@EntityGraph`** on `OrderRepository.findAll()` and `findById()` to eagerly fetch items and their products in a single query, preventing N+1 selects.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create a product |
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/orders` | Create an order |
| GET | `/api/orders` | List all orders |
| GET | `/api/orders/{id}` | Get order by ID |

### Request Examples

**Create Product**
```json
{
  "name": "Wireless Mouse",
  "price": 299.99
}
```

**Create Order**
```json
{
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 2, "quantity": 1 }
  ]
}
```

## Running Tests

```bash
./mvnw test
```

This runs both unit tests (service layer with Mockito) and integration tests (full API with MockMvc and H2).

## Postman Collection

A ready-to-use Postman collection is included at `Order_Management_API.postman_collection.json`.

To use it:

1. Open Postman and click **Import**
2. Select the `Order_Management_API.postman_collection.json` file
3. All 16 requests are pre-configured with Basic Auth at the collection level
4. Run the **Products** folder first to create test data, then run the **Orders** folder

The collection includes happy path requests, validation error cases, 404 scenarios, and a 401 authentication test.

## H2 Console

Available at `http://localhost:8080/h2-console` during development.

- JDBC URL: `jdbc:h2:mem:orderdb`
- Username: `sa`
- Password: *(empty)*

## Project Structure

```
src/main/java/za/co/deepq/ordermanagementservice/
  config/          SecurityConfig
  controller/      ProductController, OrderController
  dto/             CreateProductRequest, OrderItemRequest, CreateOrderRequest
  exception/       ResourceNotFoundException, GlobalExceptionHandler
  model/           Product, Order, OrderItem
  repository/      ProductRepository, OrderRepository
  service/         ProductService, OrderService
```

## Future Improvements

- Dockerise the application for containerised deployment
- Replace H2 with PostgreSQL for production use
- Add pagination and sorting to list endpoints
- Implement update and delete operations for products and orders
- Introduce order status tracking (PENDING, CONFIRMED, SHIPPED, DELIVERED)
- Add product stock management with inventory validation on order creation
- Implement JWT-based authentication to replace Basic Auth
- Add request rate limiting
- Set up CI/CD pipeline