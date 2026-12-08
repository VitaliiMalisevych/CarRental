# Lab 2 — Structure and data

## Class diagram (domain model)

```mermaid
classDiagram
    direction LR

    class Customer {
        Long id
        String name
        String email
        String phone
    }

    class Manager {
        Long id
        String name
        String email
    }

    class Car {
        Long id
        String brand
        String model
        String licensePlate
        BigDecimal dailyPrice
    }

    class Rental {
        Long id
        LocalDate startDate
        LocalDate endDate
        BigDecimal totalPrice
        RentalStatus status
    }

    class Payment {
        Long id
        BigDecimal amount
        PaymentStatus status
    }

    class RentalStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        ACTIVE
        COMPLETED
        CANCELLED
    }

    class PaymentStatus {
        <<enumeration>>
        SUCCESSFUL
        FAILED
    }

    Customer "1" -- "0..*" Rental : creates
    Car "1" -- "0..*" Rental : is rented through
    Manager "0..1" -- "0..*" Rental : manages
    Rental "1" -- "0..1" Payment : has

    Rental ..> RentalStatus
    Payment ..> PaymentStatus
```

How to read it:

- A Customer can create multiple Rentals; each Rental belongs to exactly one Customer.
- A Car can be associated with multiple Rentals; each Rental refers to exactly one Car.
- A Manager can manage multiple Rentals; a Rental can have zero or one Manager.
- A Rental can have zero or one Payment; each Payment belongs to exactly one Rental.
- RentalStatus defines the current state of a Rental.
- PaymentStatus defines the result of a Payment.

A rule that the diagram cannot show:

A Car cannot have overlapping Rentals in the CONFIRMED or ACTIVE state (BR-1).

## ERD

```mermaid
erDiagram
    customers ||--o{ rentals : creates
    cars ||--o{ rentals : has
    managers o|--o{ rentals : manages
    rentals ||--o| payments : has

    customers {
        bigint id PK
        varchar name
        varchar email UK
        varchar phone
    }

    managers {
        bigint id PK
        varchar name
        varchar email UK
    }

    cars {
        bigint id PK
        varchar brand
        varchar model
        varchar license_plate UK
        decimal daily_price
    }

    rentals {
        bigint id PK
        bigint customer_id FK
        bigint car_id FK
        bigint manager_id FK
        date start_date
        date end_date
        decimal total_price
        varchar status
    }

    payments {
        bigint id PK
        bigint rental_id FK,UK
        decimal amount
        varchar status
    }
```

## From the class diagram to the ERD

| In the class diagram | In the ERD | Rule used |
|---|---|---|
| class `Customer` | table `customers` | A persistent class becomes a table. |
| class `Manager` | table `managers` | A persistent class becomes a table. |
| class `Car` | table `cars` | A persistent class becomes a table. |
| class `Rental` | table `rentals` | A persistent class becomes a table. |
| class `Payment` | table `payments` | A persistent class becomes a table. |
| `Customer` to `Rental` | `rentals.customer_id` FK | One-to-many: the foreign key is on the many side. |
| `Car` to `Rental` | `rentals.car_id` FK | One-to-many: the foreign key is on the many side. |
| `Manager` to `Rental` | `rentals.manager_id` FK | Optional association: the foreign key is nullable. |
| `Rental` to `Payment` | `payments.rental_id` FK, UK | One-to-one: the foreign key must be unique. |
| `RentalStatus` | `rentals.status` | Enumeration values are stored as strings. |
| `PaymentStatus` | `payments.status` | Enumeration values are stored as strings. |
| `BigDecimal` | `decimal` | Monetary values require precise decimal representation. |
| `LocalDate` | `date` | Java dates are mapped to SQL date columns. |
| `licensePlate` | `license_plate` | Java camelCase is mapped to database snake_case. |

## Data constraints

- All primary keys are unique and non-null.
- Customer and Manager email addresses are unique within their respective tables.
- Each Car has a unique license plate.
- Each Rental must reference an existing Customer and Car.
- The Manager reference is optional when a Rental is created.
- Each Payment must reference an existing Rental.
- A Rental can have at most one Payment.
- The rental end date must be later than its start date.
- Monetary values must be positive.

**A rule the ERD cannot express — and where it will be enforced:**

- **BR-1:** A Car cannot have overlapping Rentals in the CONFIRMED or ACTIVE state.
  This rule will be enforced in RentalService using a transactional availability check.

- **BR-2:** A Rental can be confirmed only after successful payment.
  This rule will be enforced in RentalService before changing the Rental status to CONFIRMED.