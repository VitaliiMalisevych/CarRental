# Lab 3 — Behavior

## Sequence diagram: UC2 Rent Car

```mermaid
sequenceDiagram
    actor Customer
    participant App as Console Application
    participant Service as RentalService
    participant DB as PostgreSQL
    participant Provider as Payment Provider

    Customer->>App: Select car and rental period
    App->>Service: Validate rental request
    Service->>Service: Validate rental period

    alt Invalid rental period (2a)
        Service-->>App: Invalid rental period
        App-->>Customer: Display error
    else Valid rental period
        Service->>DB: Check car availability
        DB-->>Service: Availability result

        alt Car unavailable (2b)
            Service-->>App: Car unavailable
            App-->>Customer: Select another car or period
        else Car available
            Service->>Service: Calculate total rental price
            Service-->>App: Total price
            App-->>Customer: Display rental price

            Customer->>App: Confirm rental request
            App->>Service: Create rental
            Service->>DB: Begin transaction and lock car
            Service->>DB: Recheck car availability
            DB-->>Service: Availability result

            alt Car no longer available
                Service->>DB: Roll back transaction
                Service-->>App: Car unavailable
                App-->>Customer: Display error
            else Car still available
                Service->>DB: Save Rental with PENDING status
                DB-->>Service: Rental saved

                Service->>Provider: Process payment

                alt Payment successful
                    Provider-->>Service: SUCCESSFUL
                    Service->>DB: Save successful Payment
                    Service->>DB: Update Rental to CONFIRMED
                    Service->>DB: Commit transaction
                    Service-->>App: Rental confirmed
                    App-->>Customer: Display confirmation
                else Payment failed (6a)
                    Provider-->>Service: FAILED
                    Service->>DB: Save failed Payment
                    Service->>DB: Update Rental to CANCELLED
                    Service->>DB: Commit transaction
                    Service-->>App: Payment failed
                    App-->>Customer: Display error
                end
            end
        end
    end
```

How it follows the use case:

| Use case | In the diagram |
|---|---|
| Step 1 | Customer selects a car and rental period. |
| Step 2 | RentalService validates the period and checks availability. |
| Step 3 | RentalService calculates the total rental price. |
| Step 4 | Customer confirms the rental request. |
| Step 5 | System saves Rental with the PENDING status. |
| Steps 6–7 | Payment Provider processes payment and returns the result. |
| Step 8 | System saves Payment and changes Rental status to CONFIRMED. |
| Step 9 | Application displays rental confirmation. |
| Extension 2a | Invalid rental period branch. |
| Extension 2b | Car unavailable branch. |
| Extension 6a | Payment failed branch. |

Car availability is checked again before creating a rental
to prevent overlapping reservations (BR-1).

## State machine: Rental

```mermaid
stateDiagram-v2
    direction LR

    [*] --> PENDING : createRental

    PENDING --> CONFIRMED : paymentSuccessful [car available]
    PENDING --> CANCELLED : paymentFailed
    PENDING --> CANCELLED : cancelRental

    CONFIRMED --> ACTIVE : startRental [manager assigned]
    CONFIRMED --> CANCELLED : cancelRental

    ACTIVE --> COMPLETED : completeRental

    COMPLETED --> [*]
    CANCELLED --> [*]
```

The states are the values of the RentalStatus enumeration
in the [class diagram](../2-structure/README.md).

| State | Description |
|---|---|
| PENDING | Rental request is created and waiting for payment. |
| CONFIRMED | Payment is successful and the reservation is confirmed. |
| ACTIVE | The car has been handed over to the customer. |
| COMPLETED | The car has been returned and the rental is finished. |
| CANCELLED | The rental was cancelled or the payment failed. |

## State-event table

Every state meets every event. Rejected events do not change
the current state of the Rental.

| State / Event | paymentSuccessful | paymentFailed | cancelRental | startRental | completeRental |
|---|---|---|---|---|---|
| **PENDING** | → CONFIRMED if car available; else reject | → CANCELLED | → CANCELLED | reject | reject |
| **CONFIRMED** | reject | reject | → CANCELLED | → ACTIVE if manager assigned; else reject | reject |
| **ACTIVE** | reject | reject | reject | reject | → COMPLETED |
| **COMPLETED** | reject | reject | reject | reject | reject |
| **CANCELLED** | reject | reject | reject | reject | reject |

COMPLETED and CANCELLED are terminal states.

Payment processing is simulated in this educational project.
Refund processing is outside the scope of the current implementation.

## Findings

| # | Cell | What the table showed | Decision |
|---|---|---|---|
| F1 | PENDING × startRental | An unpaid rental could be started without state validation. | Allow startRental only from CONFIRMED. |
| F2 | ACTIVE × cancelRental | Cancellation could bypass the car return process. | Reject cancellation of an ACTIVE rental. |
| F3 | CONFIRMED × startRental | A rental could start without a responsible manager. | Add a manager assignment guard. |
| F4 | COMPLETED × startRental | A completed rental could be incorrectly reopened. | Make COMPLETED a terminal state. |

## Tests that follow from the model

| Test | Events | Expected | Covers |
|---|---|---|---|
| TC1 | createRental, paymentSuccessful | CONFIRMED | Main success scenario |
| TC2 | createRental, paymentFailed | CANCELLED | Failed payment |
| TC3 | createRental, startRental | PENDING, operation rejected | Invalid state transition |
| TC4 | createRental, paymentSuccessful, startRental, completeRental | COMPLETED | Full lifecycle with manager assigned |
| TC5 | createRental, cancelRental | CANCELLED | Rental cancellation |
| TC6 | createRental, paymentSuccessful, startRental, cancelRental | ACTIVE, operation rejected | Active rental protection |
| TC7 | createRental, paymentSuccessful, startRental without manager | CONFIRMED, operation rejected | Manager assignment guard |