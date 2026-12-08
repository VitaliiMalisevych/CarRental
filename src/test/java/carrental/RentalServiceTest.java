package carrental;

import carrental.enums.PaymentStatus;
import carrental.service.PaymentProvider;
import carrental.service.RentalService;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RentalServiceTest {

    private final PaymentProvider provider =
            new PaymentProvider();

    private final RentalService service =
            new RentalService(null);

    @Test
    void successfulPayment() {

        assertEquals(
                PaymentStatus.SUCCESSFUL,
                provider.processPayment(
                        new BigDecimal("7500"), true));
    }

    @Test
    void failedPayment() {

        assertEquals(
                PaymentStatus.FAILED,
                provider.processPayment(
                        new BigDecimal("8500"), false));
    }

    @Test
    void negativePaymentAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> provider.processPayment(
                        new BigDecimal("-100"), true));
    }

    @Test
    void zeroPaymentAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> provider.processPayment(
                        BigDecimal.ZERO, true));
    }

    @Test
    void invalidRentalPeriod() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.rentCar(
                        1L, 1L,
                        LocalDate.of(2026, 12, 15),
                        LocalDate.of(2026, 12, 10),
                        true));
    }

    @Test
    void sameStartAndEndDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.rentCar(
                        1L, 1L,
                        LocalDate.of(2026, 12, 10),
                        LocalDate.of(2026, 12, 10),
                        true));
    }
}