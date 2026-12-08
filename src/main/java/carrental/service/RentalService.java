package carrental.service;

import carrental.entity.*;
import carrental.enums.*;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RentalService {

    private final SessionFactory sessionFactory;
    private final PaymentProvider paymentProvider;

    public RentalService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.paymentProvider = new PaymentProvider();
    }

    public Rental rentCar(
            Long customerId,
            Long carId,
            LocalDate startDate,
            LocalDate endDate,
            boolean paymentSuccessful) {

        if (startDate == null || endDate == null
                || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "Invalid rental period");
        }

        try (Session session = sessionFactory.openSession()) {

            Transaction transaction = session.beginTransaction();

            try {

                Customer customer = session.find(
                        Customer.class, customerId);

                Car car = session.find(
                        Car.class, carId,
                        LockModeType.PESSIMISTIC_WRITE);

                if (customer == null || car == null) {
                    throw new IllegalArgumentException(
                            "Customer or car not found");
                }

                Long overlapping = session.createQuery(
                                """
                                select count(r) from Rental r
                                where r.car.id = :carId
                                and r.status in (:confirmed, :active)
                                and r.startDate < :endDate
                                and r.endDate > :startDate
                                """, Long.class)
                        .setParameter("carId", carId)
                        .setParameter("confirmed",
                                RentalStatus.CONFIRMED)
                        .setParameter("active",
                                RentalStatus.ACTIVE)
                        .setParameter("startDate", startDate)
                        .setParameter("endDate", endDate)
                        .getSingleResult();

                if (overlapping > 0) {
                    throw new IllegalStateException(
                            "Car is not available for this period");
                }

                long days = ChronoUnit.DAYS.between(
                        startDate, endDate);

                BigDecimal totalPrice = car.getDailyPrice()
                        .multiply(BigDecimal.valueOf(days));

                Rental rental = new Rental(
                        customer, car,
                        startDate, endDate, totalPrice);

                session.persist(rental);

                PaymentStatus paymentStatus =
                        paymentProvider.processPayment(
                                totalPrice, paymentSuccessful);

                Payment payment = new Payment(
                        rental, totalPrice, paymentStatus);

                session.persist(payment);

                changeStatus(rental,
                        paymentStatus == PaymentStatus.SUCCESSFUL
                                ? RentalStatus.CONFIRMED
                                : RentalStatus.CANCELLED);

                transaction.commit();

                return rental;

            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    static void changeStatus(Rental rental, RentalStatus next) {

        boolean allowed = switch (rental.getStatus()) {

            case PENDING ->
                    next == RentalStatus.CONFIRMED
                            || next == RentalStatus.CANCELLED;

            case CONFIRMED ->
                    next == RentalStatus.CANCELLED
                            || (next == RentalStatus.ACTIVE
                            && rental.getManager() != null);

            case ACTIVE ->
                    next == RentalStatus.COMPLETED;

            case COMPLETED, CANCELLED -> false;
        };

        if (!allowed) {
            throw new IllegalStateException(
                    "Invalid rental status transition");
        }

        rental.setStatus(next);
    }
}