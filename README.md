# Product Management API

A production-quality **Spring Boot 3** RESTful API for managing products in an e-commerce application.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2.5 |
| Language | Java 17 |
| ORM | Spring Data JPA + Hibernate |
| Database | MySQL |
| Validation | Bean Validation (JSR-380) + Custom validators |
| API Docs | Springdoc OpenAPI 2 (Swagger UI) |
| Build | Maven |
| Testing | JUnit 5, Mockito, MockMvc, AssertJ |

---

## Project Structure

```
product-management-api/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/productmanagement/
    │   │   ├── ProductManagementApplication.java     ← Entry point
    │   │   ├── config/
    │   │   │   └── OpenApiConfig.java                ← Swagger metadata
    │   │   ├── controller/
    │   │   │   └── ProductController.java             ← REST endpoints
    │   │   ├── dto/
    │   │   │   ├── CreateProductRequest.java
    │   │   │   ├── UpdateProductRequest.java
    │   │   │   └── PagedResponse.java
    │   │   ├── entity/
    │   │   │   └── Product.java                      ← JPA entity
    │   │   ├── exception/
    │   │   │   ├── ProductNotFoundException.java
    │   │   │   ├── ErrorResponse.java
    │   │   │   └── GlobalExceptionHandler.java        ← Centralized error handling
    │   │   ├── repository/
    │   │   │   └── ProductRepository.java             ← Spring Data JPA
    │   │   ├── service/
    │   │   │   ├── ProductService.java                ← Interface
    │   │   │   └── ProductServiceImpl.java            ← Implementation
    │   │   └── validation/
    │   │       ├── PositivePrice.java                 ← Custom annotation
    │   │       ├── PositivePriceValidator.java
    │   │       ├── NonNegativeStock.java              ← Custom annotation
    │   │       └── NonNegativeStockValidator.java
    │   └── resources/
    │       ├── application.properties                 ← MySQL configuration
    │       └── application-test.properties            ← Isolated test DB
    └── test/
        └── java/com/productmanagement/
            ├── ProductManagementApplicationTest.java  ← Context load test
            ├── controller/
            │   └── ProductControllerTest.java         ← MockMvc tests
            ├── service/
            │   └── ProductServiceTest.java            ← Mockito unit tests
            ├── repository/
            │   └── ProductRepositoryTest.java         ← @DataJpaTest
            └── validation/
                └── ProductValidatorTest.java          ← Validator unit tests
```

---

## Import into Spring Tool Suite (STS)

1. Open **STS** (Spring Tool Suite 4).
2. Go to **File → Import → Maven → Existing Maven Projects**.
3. Click **Browse**, select the `product-management-api` folder.
4. Ensure `pom.xml` is selected, then click **Finish**.
5. STS will resolve dependencies automatically (requires internet on first import).
6. Right-click `ProductManagementApplication.java` → **Run As → Spring Boot App**.

---

## Running Locally

```bash
# Option 1 — Maven wrapper
./mvnw spring-boot:run

# Option 2 — Maven installed
mvn spring-boot:run

# Option 3 — Run the JAR
mvn clean package -DskipTests
java -jar target/product-management-api-1.0.0.jar
```

The server starts on **http://localhost:8080**.

| URL | Description |
|---|---|
| http://localhost:8080/swagger-ui.html | Interactive Swagger UI |
| http://localhost:8080/api-docs | OpenAPI JSON spec |

---

## Running Tests

```bash
# All tests
mvn test

# A specific test class
mvn test -Dtest=ProductControllerTest

# With report output
mvn test surefire-report:report
# → open target/site/surefire-report.html
```

**Test coverage:**
- `ProductControllerTest` — 15 MockMvc tests (all 5 endpoints, success + error paths)
- `ProductServiceTest` — 12 Mockito unit tests (all service methods)
- `ProductRepositoryTest` — 12 `@DataJpaTest` tests (CRUD, custom queries, timestamps)
- `ProductValidatorTest` — 10 validator unit tests (boundary values, null, error messages)
- `ProductManagementApplicationTest` — context load smoke test

---

## API Reference

### GET /api/products

Returns a paginated, optionally filtered list of products.

| Parameter | Type | Default | Description |
|---|---|---|---|
| `page` | int | 1 | Page number (1-based) |
| `pageSize` | int | 10 | Items per page (max 100) |
| `name` | string | — | Filter by name substring (case-insensitive) |

**Example request:**
```
GET /api/products?page=1&pageSize=5&name=mouse
```

**Response 200:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Wireless Mouse",
      "description": "Ergonomic wireless mouse",
      "price": 29.99,
      "stockQuantity": 100,
      "createdAt": "2025-01-01T10:00:00",
      "updatedAt": "2025-01-01T10:00:00"
    }
  ],
  "page": 1,
  "pageSize": 5,
  "totalElements": 1,
  "totalPages": 1,
  "last": true
}
```

---

### GET /api/products/{id}

**Response 200:**
```json
{
  "id": 1,
  "name": "Wireless Mouse",
  "price": 29.99,
  "stockQuantity": 100,
  ...
}
```

**Response 404:**
```json
{
  "timestamp": "2025-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 99",
  "path": "/api/products/99"
}
```

---

### POST /api/products

**Request body:**
```json
{
  "name": "Wireless Mouse",
  "description": "Ergonomic wireless mouse",
  "price": 29.99,
  "stockQuantity": 150
}
```

**Response 201 Created** — returns the created product.

**Response 400** — validation failure:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed. Check 'fieldErrors' for details.",
  "fieldErrors": {
    "price": "Price must be greater than zero",
    "name": "Product name is required"
  }
}
```

---

### PUT /api/products/{id}

Same request body as POST. Returns 200 with updated product, or 404 if not found.

---

### DELETE /api/products/{id}

Returns **204 No Content** on success, **404** if not found.

---

## Validation Rules

| Field | Rule |
|---|---|
| `name` | Required, not blank, max 100 characters |
| `description` | Optional, max 500 characters |
| `price` | Required, **must be > 0** (custom `@PositivePrice`) |
| `stockQuantity` | Required, **must be >= 0** (custom `@NonNegativeStock`) |

---

## MySQL Database Configuration

Configure MySQL in `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/productdb?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=true
```

## Create MySQL Database

Run the following query in MySQL:

```sql
CREATE DATABASE productdb;
```

Note:
The original requirement referenced Entity Framework Core and DbContext,
which are specific to ASP.NET Core applications.

This project is implemented using Java Spring Boot with Spring Data JPA
and Hibernate, providing equivalent ORM and database management functionality.
