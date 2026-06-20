# RentEase ER Diagram

```mermaid
erDiagram
  AUTH_USER {
    bigint id PK
    string name
    string email UK
    string password
    string role
    string password_reset_code
    datetime password_reset_expires_at
  }

  USER_PROFILE {
    bigint id PK
    string name
    string email UK
    string role
  }

  PROPERTY {
    bigint id PK
    string title
    string location
    decimal price
    string image_url
    bigint owner_id
    boolean booked
    bigint current_booking_id
    bigint booked_by_user_id
  }

  BOOKING {
    bigint id PK
    bigint user_id
    bigint owner_id
    bigint property_id
    string property_title
    date date
    date start_date
    date end_date
    string status
  }

  PAYMENT {
    bigint id PK
    bigint user_id
    bigint owner_id
    bigint booking_id
    bigint property_id
    decimal amount
    string currency
    string gateway_provider
    string payment_method
    string status
    string transaction_id UK
    datetime next_payment_due_at
  }

  NOTIFICATION {
    bigint id PK
    string type
    string recipient
    string message
    datetime created_at
  }

  USER_PROFILE ||--o{ PROPERTY : owns
  USER_PROFILE ||--o{ BOOKING : creates
  PROPERTY ||--o{ BOOKING : reserved_by
  BOOKING ||--o{ PAYMENT : paid_by
  USER_PROFILE ||--o{ NOTIFICATION : receives
```
