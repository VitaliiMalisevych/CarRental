# Source code

The Car Rental System is implemented as a Java 21 console application using Hibernate ORM and PostgreSQL.

## Project structure

| Package | Responsibility |
|---|---|
| `carrental` | Console interface and application entry point |
| `carrental.config` | Hibernate configuration |
| `carrental.entity` | Domain entities and database mapping |
| `carrental.enums` | Rental and payment statuses |
| `carrental.service` | Rental business logic and simulated payment processing |

The implemented main use case is UC2 — Rent Car.

The application validates rental dates, checks car availability, calculates the rental price, simulates payment and stores the result in PostgreSQL.

## Run

Create a PostgreSQL database named `car_rental` and configure the `DB_USER` and `DB_PASSWORD` environment variables.

From the project root:

```bash
./mvnw compile exec:java
```

Hibernate creates the database tables automatically, and the application inserts sample data on its first run.