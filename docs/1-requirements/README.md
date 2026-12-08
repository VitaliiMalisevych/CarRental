# Lab 1 — Requirements

## Use case diagram

![Use case diagram](use-case-diagram.svg)

Source: [use-case-diagram.puml](use-case-diagram.puml)

| Actor | Kind | What they want from the system |
|---|---|---|
| **Customer** | primary, a person | Browse available cars, rent a car, and cancel a rental. |
| **Manager** | primary, a person | Manage cars, start rentals, and complete rentals. |
| **Payment Provider** | supporting, an external system | Process rental payments and return payment results. |

## Use case specification: UC2 Rent Car

| Field | Content |
|---|---|
| **Primary actor** | Customer |
| **Level** | User goal |
| **Precondition** | The customer is registered in the system. |
| **Success guarantee** | A Rental record with the CONFIRMED status and a successful Payment record are stored in the database. |

**Main success scenario**

1. Customer selects a car and specifies the rental period.
2. System validates the rental period and checks car availability.
3. System calculates the total rental price and displays it.
4. Customer confirms the rental request.
5. System creates a Rental with the PENDING status.
6. System requests payment from the Payment Provider.
7. Payment Provider confirms successful payment.
8. System saves the successful Payment and changes the Rental status to CONFIRMED.
9. System displays the rental confirmation to the Customer.

**Extensions**

- **2a.** The rental period is invalid:
  System displays an error. The use case returns to step 1.

- **2b.** The car is unavailable for the selected period:
  System informs the Customer. The use case returns to step 1.

- **6a.** Payment is unsuccessful:
  System records the failed Payment, changes the Rental status
  to CANCELLED, and informs the Customer. The use case ends.

**Words used above.**

- Rental — a reservation of a specific car for a defined period.
- Rental period — the time between the rental start and end dates.
- Payment — a transaction associated with a Rental.
- CONFIRMED — a rental with successful payment.