# Tests

The project uses JUnit 5 for automated unit testing.

Test source files are located in `src/test/java`.

## Test classes

| Test class | Tests | Responsibility |
|---|---:|---|
| RentalServiceTest | 6 | Payment processing and rental period validation |
| RentalStatusTest | 6 | Valid and invalid rental status transitions |

## Run tests

```bash
./mvnw test
```

## Results

- Total tests: 12
- Passed: 12
- Failures: 0
- Errors: 0
- Skipped: 0

All automated tests passed successfully in IntelliJ IDEA and through Maven Wrapper.

## Manual verification

- Successful car rental.
- Rejection of overlapping rentals.
- Failed payment and rental cancellation.
- Rejection of invalid rental dates.
- Persistence of rentals and payments in PostgreSQL.

Automated tests do not require a running PostgreSQL server.