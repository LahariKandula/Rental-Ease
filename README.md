# RentEase Microservices

RentEase is a Spring Boot microservices project for a property rental platform with:

- Eureka service discovery
- Spring Cloud Gateway routing
- JWT authentication
- MySQL databases per service
- CRUD APIs for users, properties, bookings, and payments
- Mock notifications for booking and payment events

## Tech Stack

- Spring Boot `3.3.13`
- Spring Cloud `2023.0.6`
- Java `17`
- Maven
- MySQL

## Project Structure

```text
RentEase1/
|-- pom.xml
|-- README.md
|-- service-registry/
|-- gateway-service/
|-- auth-service/
|-- user-service/
|-- property-service/
|-- booking-service/
|-- payment-service/
`-- notification-service/
```

## Services and Ports

| Service | Port | Database |
|---|---:|---|
| Service Registry | 8761 | None |
| API Gateway | 8080 | None |
| Auth Service | 8081 | `auth_db` |
| User Service | 8082 | `user_db` |
| Property Service | 8083 | `property_db` |
| Booking Service | 8084 | `booking_db` |
| Payment Service | 8085 | `payment_db` |
| Notification Service | 8086 | None |
| RabbitMQ | 5672 / 15672 | Message broker / management UI |

## How to Run

1. Ensure Java 17+, Maven, and MySQL are installed.
2. Use a MySQL account with create database permission or pre-create the databases.
3. Defaults are `root` / `root`. Override with `MYSQL_USERNAME` and `MYSQL_PASSWORD` if needed.
4. Build all modules from the root:

```bash
mvn clean install
```

5. Start services in this order:

```bash
mvn -pl service-registry spring-boot:run
mvn -pl gateway-service spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl user-service spring-boot:run
mvn -pl property-service spring-boot:run
mvn -pl booking-service spring-boot:run
mvn -pl payment-service spring-boot:run
mvn -pl notification-service spring-boot:run
```

## Sample API Flow

## Demo Login Data

For a fuller local demo, run `docs/schema.sql` and then `docs/demo_seed_data.sql` in MySQL. It adds these accounts plus 200 owner properties, 193 open rentals, tenant booking requests, confirmed-only payment examples, EMI/direct payment examples, and notification rows:

| Role | Email | Password |
|---|---|---|
| Owner | `laharikandual1104@gmail.com` | `lallu` |
| Tenant | `laharirajyalakshmi@gmail.com` | `lahari` |
| Admin | `123456667@gmail.com` | `12345667` |

Register:

```http
POST http://localhost:8080/auth/register
Content-Type: application/json

{
  "name": "Alice Tenant",
  "email": "alice@rentease.com",
  "password": "password123",
  "role": "TENANT"
}
```

Login:

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "email": "alice@rentease.com",
  "password": "password123"
}
```

Use the returned JWT in the `Authorization` header:

```text
Authorization: Bearer <token>
```

## Notes

- `/auth/**` is public at the gateway.
- All other routes are protected by JWT validation in the gateway.
- Booking and payment services send notification events to notification-service, with REST fallback available.
- Services register and resolve each other through Eureka by service name.

## Enterprise Case Study Coverage

RentEase now includes the mandatory enterprise layers expected for a Java Full Stack case study:

- React frontend with role-based tenant, owner, and admin workspaces.
- Spring Boot microservices using Controller -> Service -> Repository layering, DTOs, validation, and REST semantics.
- JWT authentication, RBAC at gateway/service layers, and BCrypt password/OTP hashing.
- MySQL schemas with normalized service-owned databases and indexing in `docs/schema.sql`.
- Notification service with in-app alerts, email delivery, SMTP configuration, retry attempts, and SSE streaming.
- RabbitMQ-based notification events with REST fallback for resilient service-to-service notification dispatch.
- Payment service with transaction lifecycle, simulated gateway mode, and Stripe/Razorpay readiness.
- Enterprise observability design artifacts are included under `rentease-common`; keep it as a reference module unless you install it into the local Maven repository.
- AI chatbot endpoint at `POST /notifications/chatbot` plus a React assistant widget.
- API documentation deliverables through the Postman collection and OpenAPI-ready endpoint inventory in `docs/`.
- Postman collection at `docs/RentEase.postman_collection.json`.
- ER diagram at `docs/ER_DIAGRAM.md`.
- CI pipeline at `.github/workflows/ci.yml` and local MySQL/frontend bootstrap in `docker-compose.yml`.

## Frontend

The React app lives in `outputs/rentease-react-app`.

```bash
cd outputs/rentease-react-app
npm install
npm run dev
npm test -- --watchAll=false
```

The frontend includes client validation, API retry for transient GET failures, role-based rendering, booking date-range validation, real-time payment option selection, and the RentEase Assistant widget.

## API Documentation

Gateway access is at `http://localhost:8080`. Use `docs/RentEase.postman_collection.json` for API testing and evaluation.

## Enterprise Case Study Checklist

Reviewer-facing coverage for the Enterprise-Level Java Full Stack expectation document is available at `docs/enterprise_case_study_coverage.md`.

## Configuration And Secrets

Keep secrets outside source control:

```text
SMTP_USERNAME=your-smtp-user
SMTP_PASSWORD=your-smtp-password
NOTIFICATION_EMAIL_ENABLED=true
CHATBOT_AI_ENABLED=true
CHATBOT_AI_URL=https://your-ai-service.example/chat
CHATBOT_AI_API_KEY=your-api-key
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=rentease
RABBITMQ_PASSWORD=rentease
```

If chatbot AI settings are not provided, RentEase uses a built-in FAQ assistant so the UI still works during demos.

## Source Choices

This scaffold uses Spring Boot `3.3.13` with Spring Cloud `2023.0.6`, a stable pairing documented by Spring:

- [Spring Cloud project page](https://spring.io/projects/spring-cloud)
- [Spring Cloud 2023.0.6 release post](https://spring.io/blog/2025/06/27/spring-cloud-2023-0-6-released)
