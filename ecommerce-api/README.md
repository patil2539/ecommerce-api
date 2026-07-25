# E-Commerce Backend API

A REST API for a simple e-commerce platform, built with Spring Boot. Supports user
authentication (JWT), product catalog browsing with pagination/search, a shopping cart,
and order checkout with stock management.

Built as a portfolio project to demonstrate backend fundamentals: layered architecture,
JWT-based auth, role-based access control, input validation, centralized exception
handling, and unit testing.

## Tech Stack

- **Java 17**, **Spring Boot 3**
- **Spring Data JPA** (Hibernate) + **PostgreSQL**
- **Spring Security** with **JWT** authentication
- **Bean Validation** (`jakarta.validation`)
- **springdoc-openapi** (Swagger UI)
- **JUnit 5** + **Mockito** for unit tests
- **Docker** / **Docker Compose**
- **Lombok**

## Features

- User registration & login, passwords hashed with BCrypt, JWT issued on login
- Role-based access: `USER` can browse/order, `ADMIN` can manage products & categories
  and update order status
- Product catalog: create/update/delete (admin), paginated + searchable listing (public)
- Category management (admin)
- Shopping cart: add/update/remove items, backed by the logged-in user
- Checkout: converts cart into an order, decrements stock, validates availability
- Order history per user; admins can view/update any order's status
- Centralized error handling (`@RestControllerAdvice`) — consistent JSON error shape,
  no raw stack traces returned to clients
- Request validation with meaningful field-level error messages
- API documented with Swagger UI at `/swagger-ui.html`
- Unit tests for the service layer (`ProductService`, `CartService`) using Mockito

## Project Structure

```
src/main/java/com/fresher/ecommerce/
├── config/         # Security & Swagger configuration
├── security/       # JWT util, filter, UserDetailsService
├── controller/      # REST controllers
├── service/         # Business logic
├── repository/      # Spring Data JPA repositories
├── entity/           # JPA entities
├── dto/
│   ├── request/      # Incoming request payloads (validated)
│   └── response/     # Outgoing response payloads
└── exception/        # Custom exceptions + global handler
```

## Getting Started

### Prerequisites
- Java 17+
- Maven (or use the included `mvnw`)
- PostgreSQL running locally, **or** Docker

### Option 1: Run with Docker Compose (easiest)

```bash
docker compose up --build
```

This starts Postgres and the API together. The API will be available at
`http://localhost:8080`.

### Option 2: Run locally

1. Create a Postgres database:
   ```sql
   CREATE DATABASE ecommercedb;
   ```
2. Update `src/main/resources/application.properties` if your DB credentials differ.
3. Build and run:
   ```bash
   ./mvnw clean install
   ./mvnw spring-boot:run
   ```
4. API available at `http://localhost:8080`, Swagger UI at
   `http://localhost:8080/swagger-ui.html`.

### Running tests

```bash
./mvnw test
```

## API Overview

All responses are wrapped as:
```json
{ "success": true, "message": "...", "data": { ... } }
```

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new user, returns JWT |
| POST | `/api/auth/login` | Public | Login, returns JWT |
| GET | `/api/products` | Public | List products (supports `page`, `size`, `categoryId`, `search`) |
| GET | `/api/products/{id}` | Public | Get a single product |
| POST | `/api/products` | Admin | Create a product |
| PUT | `/api/products/{id}` | Admin | Update a product |
| DELETE | `/api/products/{id}` | Admin | Delete a product |
| GET | `/api/categories` | Public | List categories |
| POST | `/api/categories` | Admin | Create a category |
| DELETE | `/api/categories/{id}` | Admin | Delete a category |
| GET | `/api/cart` | User | Get current user's cart |
| POST | `/api/cart/items` | User | Add an item to the cart |
| PUT | `/api/cart/items/{itemId}?quantity=` | User | Update item quantity |
| DELETE | `/api/cart/items/{itemId}` | User | Remove an item |
| POST | `/api/orders/checkout` | User | Place an order from the current cart |
| GET | `/api/orders` | User | List the current user's orders |
| GET | `/api/orders/{id}` | User/Admin | Get a single order (owner or admin) |
| PUT | `/api/orders/{id}/status` | Admin | Update order status |

For authenticated endpoints, send `Authorization: Bearer <token>`.

## Notes on the JWT secret

The `jwt.secret` in `application.properties` is a placeholder for local development
only. In any real deployment, load it from an environment variable
(`${JWT_SECRET}`) or a secrets manager — never commit a production secret to source
control.

## Possible Extensions

- Redis caching for the product listing endpoint
- Email notification on order placement (Spring Mail)
- Refresh tokens
- Payment gateway integration (mocked or Stripe test mode)
- CI pipeline (GitHub Actions) running `mvn test` on every push
