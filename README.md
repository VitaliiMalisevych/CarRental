# Car Rental System

Car Rental System is an application for managing car rentals.
Customers can browse available cars, rent a vehicle, and cancel their rentals.
Managers are responsible for managing vehicles and processing rentals.
The system replaces manual rental management, reduces booking conflicts,
and keeps rental and payment information in one place.

| | |
|---|---|
| **Author** | Malisevych Vitalii, IPZ-32 |
| **Roles** | Customer, Manager |
| **Main use case** | UC2 Rent Car |
| **Entity with a life cycle** | Rental: PENDING, CONFIRMED, ACTIVE, COMPLETED, CANCELLED |
| **External system** | Payment Provider |

## Labs

| Lab | What is in it | Page |
|---|---|---|
| 1 — Requirements | Use case diagram; use case specification | [Lab 1](docs/1-requirements/README.md) |
| 2 — Structure and data | Class diagram; ERD; mapping | [Lab 2](docs/2-structure/README.md) |
| 3 — Behavior | Sequence diagram; state machine | [Lab 3](docs/3-behavior/README.md) |
| 4 — Architecture | C4 model; architecture decision record | [Lab 4](docs/4-architecture/README.md) |
| 5 — Build and check | Implementation and testing | [Lab 5](docs/5-build/README.md) |

How AI was used: [docs/ai-log.md](docs/ai-log.md).

## Business rules

| # | Rule |
|---|---|
| BR-1 | A car cannot have overlapping rentals in the CONFIRMED or ACTIVE state. |
| BR-2 | A rental can be confirmed only after successful payment. |
| BR-3 | The rental end date must be later than the start date. |
| BR-4 | A rental can start only from the CONFIRMED state and with an assigned manager. |
| BR-5 | An active rental cannot be cancelled. |
| BR-6 | Completed and cancelled rentals cannot be reopened. |

## Technologies

- Java 21
- Hibernate ORM
- PostgreSQL
- Maven
- JUnit
- PlantUML
- Mermaid
- Structurizr DSL