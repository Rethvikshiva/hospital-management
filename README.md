# Hospital Management System

A hospital management system built with Java and MySQL. It has two interfaces that share the same database and the same business logic: a web page and a command-line console app.

## Features

- **Patients:** add, view, search by name, edit and delete
- **Doctors:** add, edit, delete and mark as available or unavailable
- **Appointments:** book, complete, cancel and delete, with a check that stops a doctor from being double-booked at the same time

## Tech stack

- Java 17
- Spring Boot (REST API and web server)
- JDBC with MySQL
- Maven
- HTML, CSS and JavaScript (web page)

## Project structure

    src/main/java/com/hospital/
      Main.java        console app entry point
      WebApp.java      web app entry point
      controller/      REST controllers used by the web page
      service/         business rules and validation
      dao/             database access (JDBC)
      model/           Patient, Doctor, Appointment
      util/            database connection
    src/main/resources/
      static/index.html   the web page
      schema.sql          database tables
      db.properties       database settings

The flow is: web page or console menu, then service, then DAO, then MySQL.

## Requirements

- JDK 17 or newer
- Maven
- MySQL 8 running on localhost:3306

## Setup

1. Start MySQL.
2. Open `src/main/resources/db.properties` and set `db.username` and `db.password` to match your MySQL login.
3. The `hospital` database is created automatically on first run.

## Run the web page

    mvn spring-boot:run

Then open http://localhost:8081 in your browser.

## Run the console app

    mvn exec:java -Dexec.mainClass=com.hospital.Main

Use the number keys to move through the menus. On Windows, use Command Prompt rather than Git Bash.

## Author

Rethvik Shiva
