# ECOMM Ordering Service

Order lifecycle service for the ECOMM e-commerce platform. Handles order creation from a user's cart, order retrieval, payment initiation/retry, and receives payment status callbacks from the Payment Service.

## How it fits in the platform

The platform is split into independently deployable Spring Boot services, registered with and discovered through Eureka:

| Service | Responsibility |
|---|---|
| [Auth Service](https://github.com/sarangKaliyath/ECOMM_Auth_ServiceApplication) | Identity, tokens, sessions |
| [Profile Service](https://github.com/sarangKaliyath/ECOMM_Profile_Service_Application) | User profile data (created reactively on signup) |
| [Product Service](https://github.com/sarangKaliyath/ECOMM_Product_ServiceApplication) | Product catalog |
| [Cart Service](https://github.com/sarangKaliyath/ECOMM_Cart_Service_Application) | Shopping cart |
| **Ordering Service** [*(this repo)*](https://github.com/sarangKaliyath/ECOMM_Ordering_Service_Application) | Order lifecycle |
| [Payment Service](https://github.com/sarangKaliyath/ECOMM_Payment_Gateway_Service_Application) | Payment processing |
| [Email Service](https://github.com/sarangKaliyath/ECOMM_Email_Service_Application) | Transactional email delivery |
| [Service Discovery](https://github.com/sarangKaliyath/ECOMM_Service_Discovery_Application) | Eureka registry |

## Tech stack

- Java 17, Spring Boot 3.3.3, Spring Cloud 2023.0.3
- Spring Web, Spring Security, Spring Data JPA
- MySQL (`mysql-connector-j`)
- Netflix Eureka client (service discovery)
- OpenFeign (inter-service HTTP calls)
- JJWT (`io.jsonwebtoken`) for JWT validation
- Lombok

## Architecture

- Order creation composes data from three other services via Feign (load-balanced through Eureka):
  - **Profile Service** — resolve the shipping address by ID
  - **Cart Service** — snapshot the current user's cart items
  - **Payment Service** — initiate payment and obtain a payment URL
- The caller's `Authorization` header is forwarded on every outbound Feign call (`config/FeignClientConfig.java`).
- All cross-service communication is synchronous HTTP — there is no message broker (no Kafka) in this service.
- Incoming requests are authenticated via a stateless JWT filter (`security/JwtAuthenticationFilter.java`) that validates the bearer token and populates the current user (`@CurrentUser AuthenticatedUser`) into the security context. This service validates tokens issued elsewhere (Auth Service) — it does not issue them.
- The payment status callback endpoint is not JWT-protected; it's secured with a shared `X-Internal-Api-Key` header instead, since it's called server-to-server by the Payment Service.

## Order lifecycle

1. **Create order** — `POST /orders` with a `shippingAddressId`. The service fetches the address (Profile Service) and cart (Cart Service, rejecting empty carts), builds the order and its line items in `PENDING` status, then calls the Payment Service to obtain a `paymentUrl`. If payment initiation fails, the order is still persisted as `PENDING` with no payment URL rather than being lost.
2. **Payment callback** — the Payment Service calls back on `POST /orders/internal/{orderNumber}/payment-status` with the payment result. A `PAID` status confirms the order (`orderStatus=CONFIRMED`); anything else marks the payment `FAILED` and leaves the order `PENDING`.
3. **Retry payment** — `POST /orders/{orderNumber}/retry-payment` lets the owning user re-initiate payment for an order still stuck in `PENDING`, obtaining a fresh payment URL.

## API

All `/orders/**` endpoints (except `internal`) require a valid `Authorization: Bearer <jwt>` header.

| Method | Path | Description |
|---|---|---|
| POST | `/orders` | Create a new order from the current user's cart |
| GET | `/orders` | Paginated list of the current user's orders (newest first) |
| GET | `/orders/pending` | Paginated list of the current user's pending orders |
| GET | `/orders/{orderNumber}` | Get full detail of an order owned by the user |
| POST | `/orders/{orderNumber}/retry-payment` | Re-initiate payment for a pending order |
| POST | `/orders/internal/{orderNumber}/payment-status` | Internal callback used by the Payment Service to report payment result (requires `X-Internal-Api-Key` header, not JWT) |

## Configuration

Key properties (`src/main/resources/application.properties`):

| Property | Purpose | Default |
|---|---|---|
| `server.port` | HTTP port | `8086` (env `SERVER_PORT`) |
| `spring.datasource.url` | MySQL connection URL | `jdbc:mysql://localhost:3306/shop_easy_order_db` |
| `spring.datasource.username` / `password` | MySQL credentials | `root` / `root` |
| `spring.jpa.hibernate.ddl-auto` | Schema management | `update` |
| `eureka.client.service-url.defaultZone` | Eureka registry URL | `http://localhost:8761/eureka/` |
| `jwt.secret` | HMAC secret used to validate incoming JWTs | placeholder — override in real environments |
| `internal.api-key` | Shared secret required on the payment-status callback | env `INTERNAL_API_KEY` (required, no default) |

> The datasource credentials and JWT secret in `application.properties` are development defaults. Externalize them (env vars / secrets manager) before deploying anywhere shared.

## Running locally

Prerequisites: MySQL running locally with a `shop_easy_order_db` database, and the Eureka Service Discovery app running at `localhost:8761`. For full functionality, Profile Service, Cart Service, and Payment Service should also be registered with Eureka.

```bash
# set the required env var
export INTERNAL_API_KEY=some-shared-secret

# build
./mvnw clean install

# run
./mvnw spring-boot:run
```

Or run the packaged jar:

```bash
java -jar target/ECOMM_Ordering_Service_Application-0.0.1-SNAPSHOT.jar
```

On Windows, use `mvnw.cmd` in place of `./mvnw`.
