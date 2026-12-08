package carrental;

import carrental.config.HibernateConfig;
import carrental.entity.*;
import carrental.service.RentalService;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        SessionFactory factory =
                HibernateConfig.getSessionFactory();

        RentalService service = new RentalService(factory);

        try (Scanner scanner = new Scanner(System.in)) {

            seedData(factory);

            while (true) {

                System.out.println("\n=== CAR RENTAL SYSTEM ===");
                System.out.println("1. Browse cars");
                System.out.println("2. Rent car");
                System.out.println("3. View rentals");
                System.out.println("0. Exit");
                System.out.print("Select: ");

                String choice = scanner.nextLine();

                try {

                    switch (choice) {
                        case "1" -> showCars(factory);
                        case "2" -> rentCar(scanner, factory, service);
                        case "3" -> showRentals(factory);
                        case "0" -> {
                            return;
                        }
                        default -> System.out.println("Invalid option");
                    }

                } catch (RuntimeException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }

        } finally {
            HibernateConfig.shutdown();
        }
    }

    private static void seedData(SessionFactory factory) {

        try (Session session = factory.openSession()) {

            Transaction tx = session.beginTransaction();

            if (session.createQuery(
                            "select count(c) from Car c", Long.class)
                    .getSingleResult() == 0) {

                session.persist(new Car(
                        "BMW", "320i F30", "AT3200AA",
                        new BigDecimal("1500")));

                session.persist(new Car(
                        "Audi", "A4 B9", "AT4000AA",
                        new BigDecimal("1700")));

                session.persist(new Car(
                        "Skoda", "Octavia A5", "AT1600AA",
                        new BigDecimal("900")));
            }

            if (session.createQuery(
                            "select count(c) from Customer c", Long.class)
                    .getSingleResult() == 0) {

                session.persist(new Customer(
                        "Vitalii", "customer@example.com",
                        "0500000000"));
            }

            if (session.createQuery(
                            "select count(m) from Manager m", Long.class)
                    .getSingleResult() == 0) {

                session.persist(new Manager(
                        "Manager", "manager@example.com"));
            }

            tx.commit();
        }
    }

    private static void showCars(SessionFactory factory) {

        try (Session session = factory.openSession()) {

            var cars = session.createQuery(
                    "from Car order by id", Car.class).list();

            System.out.println("\n=== CARS ===");

            for (Car car : cars) {

                System.out.printf(
                        "%d. %s %s | %s | %s UAH/day%n",
                        car.getId(),
                        car.getBrand(),
                        car.getModel(),
                        car.getLicensePlate(),
                        car.getDailyPrice());
            }
        }
    }

    private static void rentCar(
            Scanner scanner,
            SessionFactory factory,
            RentalService service) {

        showCars(factory);

        System.out.print("Car ID: ");
        Long carId = Long.parseLong(scanner.nextLine());

        System.out.print("Start date (YYYY-MM-DD): ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine());

        System.out.print("End date (YYYY-MM-DD): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine());

        Long customerId;
        BigDecimal dailyPrice;

        try (Session session = factory.openSession()) {

            customerId = session.createQuery(
                            "select c.id from Customer c order by c.id",
                            Long.class)
                    .setMaxResults(1)
                    .getSingleResult();

            Car car = session.find(Car.class, carId);

            if (car == null) {
                throw new IllegalArgumentException("Car not found");
            }

            dailyPrice = car.getDailyPrice();
        }

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid rental period");
        }

        long days = java.time.temporal.ChronoUnit.DAYS
                .between(startDate, endDate);

        System.out.println("Total price: "
                + dailyPrice.multiply(BigDecimal.valueOf(days))
                + " UAH");

        System.out.print("Confirm rental (y/n): ");

        if (!scanner.nextLine().equalsIgnoreCase("y")) {
            System.out.println("Operation cancelled");
            return;
        }

        System.out.print("Simulate successful payment (y/n): ");

        boolean successful =
                scanner.nextLine().equalsIgnoreCase("y");

        Rental rental = service.rentCar(
                customerId,
                carId,
                startDate,
                endDate,
                successful);

        System.out.println("\nRental ID: " + rental.getId());
        System.out.println("Total: " + rental.getTotalPrice());
        System.out.println("Status: " + rental.getStatus());
    }

    private static void showRentals(SessionFactory factory) {

        try (Session session = factory.openSession()) {

            var rentals = session.createQuery(
                            "from Rental order by id", Rental.class)
                    .list();

            System.out.println("\n=== RENTALS ===");

            for (Rental rental : rentals) {

                System.out.printf(
                        "%d | %s %s | %s - %s | %s UAH | %s%n",
                        rental.getId(),
                        rental.getCar().getBrand(),
                        rental.getCar().getModel(),
                        rental.getStartDate(),
                        rental.getEndDate(),
                        rental.getTotalPrice(),
                        rental.getStatus());
            }
        }
    }
}