# AI log

## Lab 1 — 2026-12-08

ChatGPT was used to help define system requirements, describe
the main rental scenario, and prepare the use case diagram.
I accepted suggestions regarding business rules and rental
states. I chose local PlantUML generation instead of an online
editor and verified the generated SVG diagram.

## Lab 2 — 2026-12-08

ChatGPT was used to help prepare the class diagram, ERD,
and mapping between domain classes and database tables.
I accepted suggestions regarding entity relationships,
data types, and constraints. I chose a simplified model
with one payment per rental and optional manager assignment
to avoid unnecessary complexity.

## Lab 3 — 2026-12-08

ChatGPT was used to help prepare the sequence diagram,
state machine, and state-event table. I accepted suggestions
regarding availability checks, payment failure handling,
and invalid state transitions. Refund processing was excluded
to avoid unnecessary complexity in the educational project.

## Lab 4 — 2026-12-08

ChatGPT was used to help prepare the Structurizr DSL
model and architecture decision record. A monolithic
Java console application with PostgreSQL was selected.
Microservices and a separate web interface were excluded
to avoid unnecessary complexity. The architecture diagrams
were generated using Structurizr Playground.

## Lab 5 — 2026-12-08

ChatGPT was used to help implement the Java entities,
Hibernate configuration, rental service, console interface,
simulated payment provider and JUnit tests.
I configured PostgreSQL, ran the application and verified
the database records and rental scenarios.
All 12 automated tests passed in IntelliJ IDEA and through
Maven Wrapper. I accepted the simplified console interface
and simulated payment processing to focus on UC2.