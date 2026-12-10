# AttendMe – Smart Classroom Attendance Management System

## 1. Project Overview

AttendMe is a smart classroom attendance management system designed to simplify and organize attendance tracking for students and instructors.

The system provides a centralized platform for managing users, courses, sections, classroom sessions, and attendance records.

## 2. Main Features

- User authentication and role-based access.
- Student, instructor, and administrator management.
- Course and section management.
- Classroom session management.
- Student attendance check-in.
- Attendance tracking and reports.

## 3. Technologies Used

- **Programming Language:** Java 17
- **Backend Framework:** Spring Boot
- **Frontend:** HTML, CSS, JavaScript
- **Database:** MySQL
- **Data Access:** Spring Data JPA
- **Security:** Spring Security and JWT
- **Build Tool:** Maven
- **Testing:** JUnit, Mockito, MockMvc, H2, and Selenium

## 4. Project Architecture

The system follows a structured architecture consisting of three main layers:

- **Presentation Layer:** HTML, CSS, and JavaScript.
- **Application Layer:** Java and Spring Boot.
- **Database Layer:** MySQL.

## 5. Requirements

To run the project, you need:

- Java Development Kit (JDK) 17 or later.
- MySQL Server.
- Maven (or use the included Maven Wrapper).

## 6. Database Configuration

The application uses MySQL as its database management system.

The default database connection settings are configured in `application.properties`:

- **Database Server:** MySQL
- **Host:** localhost
- **Port:** 3307
- **Database Name:** attendme
- **Username:** root
- **Password:** 123456

The database connection can be customized using the following environment variables:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

Make sure MySQL Server is running before starting the application.

The application is configured to create the database if it does not already exist.

The project includes database initialization scripts:

- `schema.sql`
- `data.sql`

## 7. How to Run the Project

### Step 1: Clone the Repository

```bash
git clone https://github.com/DanaR72/attendme.git
```

### Step 2: Open the Project

Open the project folder using your preferred Java IDE.

### Step 3: Configure MySQL

Make sure MySQL Server is running and the database connection settings match the configuration in `application.properties`.

### Step 4: Run the Application

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

### Step 5: Access the Application

Open your browser and visit:

http://localhost:8080

## 8. Testing

The project includes automated tests for different parts of the system:

- Unit Testing
- Integration Testing
- Input Validation Testing
- System Testing

Testing tools include JUnit, Mockito, Spring Boot Test, MockMvc, H2, and Selenium.

## 9. Team Members

- Wasan Alharbi
- Najwan Ahmed
- Lama Mahdi Alharbi
- Anfal Abdoalkarem Faiatah
- Dana Rami Abualfaraj

## 10. GitHub Repository

[AttendMe GitHub Repository](https://github.com/DanaR72/attendme)

This repository is used to organize and share the source code and related files for the AttendMe project.
