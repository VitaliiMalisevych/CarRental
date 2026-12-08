package carrental.config;

import carrental.entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateConfig {

    private static final SessionFactory sessionFactory =
            buildSessionFactory();

    private static SessionFactory buildSessionFactory() {

        Configuration configuration = new Configuration();

        configuration.setProperty(
                "hibernate.connection.driver_class",
                "org.postgresql.Driver");

        configuration.setProperty(
                "hibernate.connection.url",
                "jdbc:postgresql://localhost:5432/car_rental");

        configuration.setProperty(
                "hibernate.connection.username",
                System.getenv().getOrDefault("DB_USER", "postgres"));

        configuration.setProperty(
                "hibernate.connection.password",
                System.getenv().getOrDefault("DB_PASSWORD", ""));

        configuration.setProperty(
                "hibernate.hbm2ddl.auto", "update");

        configuration.setProperty(
                "hibernate.show_sql", "false");

        configuration.setProperty(
                "hibernate.format_sql", "true");

        configuration.addAnnotatedClass(Car.class);
        configuration.addAnnotatedClass(Customer.class);
        configuration.addAnnotatedClass(Manager.class);
        configuration.addAnnotatedClass(Rental.class);
        configuration.addAnnotatedClass(Payment.class);

        return configuration.buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        sessionFactory.close();
    }
}