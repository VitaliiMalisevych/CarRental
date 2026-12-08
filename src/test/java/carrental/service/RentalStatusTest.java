package carrental.service;

import carrental.entity.Rental;
import carrental.entity.Manager;
import carrental.enums.RentalStatus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RentalStatusTest {

    @Test
    void cannotStartPendingRental() {
        Rental rental = new Rental();

        assertThrows(IllegalStateException.class,
                () -> RentalService.changeStatus(
                        rental, RentalStatus.ACTIVE));
    }

    @Test
    void canCancelPendingRental() {
        Rental rental = new Rental();

        RentalService.changeStatus(
                rental, RentalStatus.CANCELLED);

        assertEquals(
                RentalStatus.CANCELLED, rental.getStatus());
    }

    @Test
    void cannotStartWithoutManager() {
        Rental rental = new Rental();
        rental.setStatus(RentalStatus.CONFIRMED);

        assertThrows(IllegalStateException.class,
                () -> RentalService.changeStatus(
                        rental, RentalStatus.ACTIVE));
    }

    @Test
    void canCompleteActiveRental() {
        Rental rental = new Rental();
        rental.setStatus(RentalStatus.CONFIRMED);
        rental.setManager(new Manager());

        RentalService.changeStatus(
                rental, RentalStatus.ACTIVE);

        RentalService.changeStatus(
                rental, RentalStatus.COMPLETED);

        assertEquals(
                RentalStatus.COMPLETED, rental.getStatus());
    }

    @Test
    void cannotCancelActiveRental() {
        Rental rental = new Rental();
        rental.setStatus(RentalStatus.ACTIVE);

        assertThrows(IllegalStateException.class,
                () -> RentalService.changeStatus(
                        rental, RentalStatus.CANCELLED));
    }

    @Test
    void cannotReopenCancelledRental() {
        Rental rental = new Rental();
        rental.setStatus(RentalStatus.CANCELLED);

        assertThrows(IllegalStateException.class,
                () -> RentalService.changeStatus(
                        rental, RentalStatus.PENDING));
    }
}