# Hospital Management System

A console-based Hospital Management System built with **Java 17**, **Maven**, and **MySQL**.

## Features

- **Patient Management** - Add, view, search, update, delete patients
- **Doctor Management** - Add, view, search by specialty, update, delete doctors
- **Appointment Management** - Book, view, cancel, complete appointments with doctor availability checking
- **Database Integration** - MySQL with proper foreign key relationships
- **Input Validation** - Comprehensive validation on all user inputs

## Tech Stack

- Java 17
- Maven 3.8+
- MySQL 8.0+
- MySQL Connector/J 8.0.33
- Jackson (for config parsing)

## Project Structure

```
src/
├── main/
│   ├── java/com/hospital/
│   │   ├── Main.java                 # Entry point with console UI
│   │   ├── model/
│   │   │   ├── Patient.java
│   │   │   ├── Doctor.java
│   │   │   └── Appointment.java
│   │   ├── dao/
│   │   │   ├── PatientDAO.java
│   │   │   ├── DoctorDAO.java
│   │   │   └── AppointmentDAO.java
│   │   ├── service/
│   │   │   ├── PatientService.java
│   │   │   ├── DoctorService.java
│   │   │   └── AppointmentService.java
│   │   └── util/
│   │       └── DatabaseUtil.java
│   └── resources/
│       ├── db.properties             # Database configuration
│       └── schema.sql                # Database schema & sample data
└── test/                             # Unit tests (to be added)
```

## Prerequisites

1. **Java 17+** installed and in PATH
2. **Maven 3.8+** installed and in PATH
3. **MySQL Server 8.0+** running

## Setup

### 1. Configure Database

Edit `src/main/resources/db.properties` with your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/hospital?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=your_username
db.password=your_password
```

### 2. Build the Project

```bash
mvn clean compile
```

### 3. Initialize Database

Run the schema SQL to create tables and sample data:

```bash
# Option 1: Using MySQL command line
mysql -u root -p < src/main/resources/schema.sql

# Option 2: The application will auto-create schema on first run (if createDatabaseIfNotExist=true)
```

### 4. Run the Application

```bash
# Using Maven
mvn exec:java -Dexec.mainClass="com.hospital.Main"

# Or build a JAR and run
mvn package
java -cp target/hospital-management-1.0.0.jar:target/lib/* com.hospital.Main
```

## Usage

The application presents a menu-driven console interface:

```
┌────────────────────────────────────────────────────────────┐
│                    MAIN MENU                               │
├────────────────────────────────────────────────────────────┤
│  1. Patient Management                                     │
│  2. Doctor Management                                      │
│  3. Appointment Management                                 │
│  4. Exit                                                   │
└────────────────────────────────────────────────────────────┘
```

### Patient Management
- Add new patients with name, age, gender, contact info
- View all patients in a formatted table
- Search patients by name
- Update patient details
- Delete patients

### Doctor Management
- Add new doctors with name, specialty, contact info
- View all doctors or only available ones
- Search doctors by specialty
- Update doctor availability
- Delete doctors

### Appointment Management
- Book appointments (checks doctor availability automatically)
- View all appointments with patient/doctor names
- Filter by patient, doctor, or date range
- Cancel or complete appointments
- Delete appointments

## Sample Data

The schema includes 5 sample doctors and 5 sample patients for testing.

## Architecture

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Main      │────▶│  Services   │────▶│    DAOs     │
│  (UI)       │     │ (Business   │     │  (Data      │
│             │     │  Logic)     │     │  Access)    │
└─────────────┘     └─────────────┘     └─────────────┘
                                               │
                                               ▼
                                        ┌─────────────┐
                                        │  MySQL DB   │
                                        └─────────────┘
```

- **Models** - Plain Java objects (POJOs) representing entities
- **DAOs** - Data Access Objects handling all SQL operations
- **Services** - Business logic, validation, transaction coordination
- **Main** - Console UI and menu navigation

## Development

### Run Tests
```bash
mvn test
```

### Package for Distribution
```bash
mvn package
```
Creates a JAR with dependencies in `target/lib/`.

## Troubleshooting

### "Database connection failed"
- Ensure MySQL is running: `systemctl status mysql` or `brew services list`
- Check credentials in `db.properties`
- Verify database exists or `createDatabaseIfNotExist=true` in URL

### "Driver not found"
- Run `mvn compile` to download dependencies
- Or `mvn dependency:resolve`

### "Table doesn't exist"
- Run the schema.sql file manually
- Or ensure the JDBC URL has `createDatabaseIfNotExist=true`

## License

MIT License - Feel free to use for learning or projects.