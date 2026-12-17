# Vehicle Service Booking System

A Java desktop application for creating vehicle service appointments and viewing saved bookings. The JavaFX interface collects customer, vehicle, service, date, and time details. It validates booking information, saves bookings to MySQL with JDBC, and loads existing bookings into a table. Database work runs in background threads so the interface remains responsive.

## Requirements

- JDK 17 or newer (the source uses modern Java language features).
- JavaFX SDK compatible with your JDK.
- MySQL Server.
- MySQL Connector/J (the MySQL JDBC driver).
- IntelliJ IDEA, or another Java IDE configured with JavaFX and the MySQL driver.

## Database setup

Run this SQL in MySQL to create the database and table expected by the application:

```sql
CREATE DATABASE vehicle_service_db;
USE vehicle_service_db;

CREATE TABLE service_booking (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    vehicle_registration VARCHAR(10) NOT NULL,
    vehicle_model VARCHAR(100) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(5) NOT NULL
);
```

Start MySQL before launching the application. The default connection settings are:

- URL: `jdbc:mysql://localhost:3306/vehicle_service_db`
- User: `root`
- Password: empty

To use different settings, set these environment variables in the application's run configuration:

| Variable | Purpose | Default |
| --- | --- | --- |
| `DB_URL` | JDBC connection URL | `jdbc:mysql://localhost:3306/vehicle_service_db` |
| `DB_USER` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | empty |

## IntelliJ setup and run

1. Open this project folder in IntelliJ IDEA and configure a JDK (17 or newer) for the project.
2. Add the JavaFX SDK libraries to the project and configure the JavaFX runtime options for your operating system. IntelliJ's JavaFX project setup guide describes the required VM options, including `--module-path` and `--add-modules javafx.controls`.
3. Download MySQL Connector/J and add its JAR to the project: **File → Project Structure → Libraries → + → Java**, then select the Connector/J JAR. Make sure it is included on the runtime classpath.
4. Create the MySQL database and table using the SQL above, and make sure the MySQL server is running.
5. Open `src/Launcher.java` and run its `main` method. `Launcher` starts the JavaFX application in `Main`.
6. Enter a booking and choose **Book Service**. Choose **View Bookings** to load saved appointments into the table.

If JavaFX or the MySQL driver is missing from the runtime configuration, the application will not start or connect successfully. Database connection and table errors are reported in the status area.

## Main source files

- `src/Main.java` — JavaFX interface and event handling.
- `src/ServiceBooking.java` — booking data model.
- `src/BookingValidator.java` — input and appointment validation.
- `src/DatabaseManager.java` — JDBC settings, inserts, and booking queries.
- `src/InsertBookingTask.java` — background task for saving a booking.
- `src/LoadBookingsTask.java` — background task for loading bookings.
- `src/Launcher.java` — application entry point.
