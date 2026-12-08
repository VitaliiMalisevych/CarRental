# Lab 4 — Architecture

The model is defined in one file:
[workspace.dsl](workspace.dsl) (Structurizr DSL).
Both diagrams are views of the same architecture model.

## System context view

![System context view](context.svg)

The Car Rental System interacts with two human actors:
Customer and Manager, and one external system:
Payment Provider.

## Container view

![Container view](containers.svg)

| Container | Technology | What it is responsible for |
|---|---|---|
| Console Application | Java 21, Hibernate ORM | User interaction, rental management, business rules, and payment processing integration. |
| Database | PostgreSQL | Stores customers, managers, cars, rentals, and payments. |

## ADR-001 — Use a monolithic console application

**Status:** accepted

**Context.**

The Car Rental System must support rental management,
availability validation, and payment processing.

According to BR-1, overlapping rentals must be prevented.
According to BR-2, a rental can be confirmed only
after successful payment.

The system is a small educational project and does not
require independently deployed application services.

**Decision.**

The system uses a monolithic Java console application
with Hibernate ORM and a PostgreSQL database.

RentalService implements rental business rules.
Database transactions and car locking prevent
overlapping reservations.

The external Payment Provider is simulated.

**Consequences.**

- Simplified development and deployment.
- Business rules are managed in one application.
- Database transactions provide consistent rental data.
- No additional web server or REST API is required.
- Application components cannot be deployed independently.
- The console interface is less convenient than a web interface.

**Alternatives that were rejected.**

- Microservices architecture: unnecessary complexity
  for a small educational project.
- Web application with REST API: requires additional
  frontend and backend infrastructure.