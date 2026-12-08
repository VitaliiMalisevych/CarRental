# Lab 5 — Build and check

## What was built

UC2 — Rent Car was implemented from the Java console interface through the rental service and simulated payment provider to the PostgreSQL database.

| File | What it is | Model it follows |
|---|---|---|
| [Main.java](../../src/main/java/carrental/Main.java) | Console interface | Lab 1 — Use cases, Lab 4 — Container diagram |
| [RentalService.java](../../src/main/java/carrental/service/RentalService.java) | Rental business logic | Lab 3 — Sequence diagram and state machine |
| [PaymentProvider.java](../../src/main/java/carrental/service/PaymentProvider.java) | Simulated external payment system | Lab 3 — Sequence diagram |
| [entity/](../../src/main/java/carrental/entity/) | Domain entities | Lab 2 — Class diagram and ERD |
| [enums/](../../src/main/java/carrental/enums/) | Rental and payment statuses | Lab 2 — Class diagram, Lab 3 — State machine |
| [HibernateConfig.java](../../src/main/java/carrental/config/HibernateConfig.java) | Database configuration | Lab 4 — Container diagram |
| [RentalServiceTest.java](../../src/test/java/carrental/RentalServiceTest.java) | Payment and date validation tests | Lab 1 — Business rules |
| [RentalStatusTest.java](../../src/test/java/carrental/service/RentalStatusTest.java) | State transition tests | Lab 3 — State-event table |

## How to run it

Requirements:

- Java 21
- PostgreSQL
- Maven Wrapper (included in the repository)

Create a PostgreSQL database:

```sql
CREATE DATABASE car_rental;
```

Configure database credentials using environment variables:

```bash
export DB_USER=your_username
```

```bash
export DB_PASSWORD=your_password
```

From the project root, make the Maven Wrapper executable:

```bash
chmod +x mvnw
```

Start the application:

```bash
./mvnw compile exec:java
```

Hibernate automatically creates the required tables. Sample cars, a customer and a manager are inserted when the corresponding tables are empty.

Run automated tests:

```bash
./mvnw test
```

The automated tests do not require a running database.

### Successful scenario

```text
Select: 2
Car ID: 1
Start date (YYYY-MM-DD): 2026-12-10
End date (YYYY-MM-DD): 2026-12-15
Total price: 7500.00 UAH
Confirm rental (y/n): y
Simulate successful payment (y/n): y

Rental ID: 1
Total: 7500.00
Status: CONFIRMED
```

### Refused scenario

An attempt to rent the same car during an overlapping period:

```text
Select: 2
Car ID: 1
Start date (YYYY-MM-DD): 2026-12-12
End date (YYYY-MM-DD): 2026-12-14
Total price: 3000.00 UAH
Confirm rental (y/n): y
Simulate successful payment (y/n): y

Error: Car is not available for this period
```

### Test results

```text
Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

All 12 automated tests passed in IntelliJ IDEA and through Maven Wrapper.

Successful rentals, overlapping rental rejection, failed payments, invalid dates and database persistence were also verified manually.

## The state machine in the code

File: `src/main/java/carrental/service/RentalService.java`

Method: `changeStatus()`

The method checks whether a rental can move to the requested state.

```java
boolean allowed = switch (rental.getStatus()) {
    case PENDING -> next == RentalStatus.CONFIRMED
            || next == RentalStatus.CANCELLED;
    case CONFIRMED -> next == RentalStatus.CANCELLED
            || (next == RentalStatus.ACTIVE
                && rental.getManager() != null);
    case ACTIVE -> next == RentalStatus.COMPLETED;
    case COMPLETED, CANCELLED -> false;
};

if (!allowed) {
    throw new IllegalStateException("Invalid rental status transition");
}
rental.setStatus(next);
```

During UC2, the payment result determines whether the rental becomes CONFIRMED or CANCELLED.

The transition method validates the lifecycle but does not independently query the database for payment confirmation.

## Code against the models

Each row compares one thing in the models with the code. **Convergence** — the code is as designed. **Divergence** — the code has something the models do not. **Absence** — the models have something the code does not.

| # | In the models | In the code | Verdict | Decision |
|---|---|---|---|---|
| 1 | Five domain entities in the class diagram and ERD | Five Hibernate entities mapped to PostgreSQL tables | Convergence | Keep |
| 2 | Rental states and allowed transitions | RentalStatus enum and changeStatus() method | Convergence | Keep |
| 3 | Overlapping confirmed or active rentals are forbidden | Availability query and pessimistic car locking inside a transaction | Convergence | Keep |
| 4 | Successful payment confirms a rental; failed payment cancels it | Simulated payment result determines the rental status in rentCar() | Convergence | Keep |
| 5 | Availability is checked before customer confirmation and checked again inside the transaction | Availability is checked only inside the rental transaction, after customer confirmation | Absence | Accept for the current prototype; the transactional check still prevents overlapping rentals |
| 6 | Manager can manage cars, start rentals and complete rentals | Manager entity and state transition logic exist, but no manager console menu is implemented | Absence | Accept because Lab 5 focuses on UC2 |
| 7 | Console application and PostgreSQL containers with an external payment provider | Java console application, Hibernate, PostgreSQL and simulated PaymentProvider | Convergence | Keep |
| 8 | Customer performs the rental use case | A predefined test customer is selected automatically without authentication | Divergence | Accept to simplify the educational prototype |
| 9 | Positive prices and valid rental periods are structural constraints | Date and payment amount validation are implemented in Java, but corresponding database CHECK constraints are absent | Absence | Accept for the prototype; add database constraints in a future version |
| 10 | Rental confirmation requires successful payment | The main rental scenario enforces this rule, but the public entity setter can bypass transition validation | Absence | Accept as a known limitation; encapsulate status changes in a future version |

**What the comparison showed.** The implemented UC2 follows the main domain model, rental lifecycle, business rules and selected architecture. Some differences remain because the implementation focuses on one use case rather than the complete system. Manual database verification and 12 successful unit tests provide evidence that the implemented scenarios behave as expected.