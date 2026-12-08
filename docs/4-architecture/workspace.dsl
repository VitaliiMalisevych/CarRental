workspace "Car Rental System" "System for managing car rentals." {

    model {
        customer = person "Customer" "Browses cars, rents cars and cancels rentals."

        manager = person "Manager" "Manages cars and processes rentals."

        carRental = softwareSystem "Car Rental System" "Manages cars, rentals and payments." {

            app = container "Console Application" "Provides the user interface and implements rental business rules." "Java 21, Hibernate ORM"

            database = container "Database" "Stores customers, managers, cars, rentals and payments." "PostgreSQL" "Database"
        }

        paymentProvider = softwareSystem "Payment Provider" "Processes rental payments." "External"

        customer -> app "Browses cars and manages own rentals"
        manager -> app "Manages cars and processes rentals"

        app -> database "Reads and writes rental data" "JDBC / SQL"

        app -> paymentProvider "Requests payment and receives result" "Simulated integration"
    }

    views {
        systemContext carRental "context" {
            include *
            autolayout tb
        }

        container carRental "containers" {
            include *
            autolayout tb
        }

        styles {
            element "Person" {
                shape Person
                background #08427b
                color #ffffff
            }

            element "Software System" {
                background #1168bd
                color #ffffff
            }

            element "External" {
                background #8a8a8a
                color #ffffff
            }

            element "Container" {
                background #438dd5
                color #ffffff
            }

            element "Database" {
                shape Cylinder
            }
        }
    }
}