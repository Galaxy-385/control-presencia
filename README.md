ControlPresence is a desktop application developed in Java for managing employee attendance and working schedules. It provides tools to register attendance events, manage employees, organize schedules, record incidents and consult attendance reports.
- Dashboard: Displays attendance statistics and recent activity.
- People Management: Create, consult, update and delete employee records.
- Working Schedules: Create and manage continuous and split working schedules.
- Schedule Assignments: Assign working schedules to employees.
- On-call Duties: Register and consult employee on-call duties.
- Attendance Management: Register clock-in and clock-out events and consult attendance records.
- Incidents: Register and consult employee attendance incidents.
- Reports: Generate attendance summaries for selected periods.
- Java 25
- JavaFX 25.0.1
- Maven
- PostgreSQL
- JUnit 5.12.2
The project follows a layered architecture inspired by Hexagonal Architecture and the Dependency Inversion Principle.

The source code is organized into the following main packages:
- domain: Contains the business models, rules and domain services.
- application: Contains the use cases that coordinate the application's operations.
- ports: Defines the interfaces used to communicate with external components.
- adapters: Contains the implementations that connect the application to external technologies, including JavaFX and PostgreSQL.
This structure separates business logic from infrastructure and user interface concerns.
Before running the application, make sure you have installed:
- JDK 25
- Apache Maven
- PostgreSQL
1. Create a PostgreSQL database named controlpresence.
2. Execute the SQL script located at:
   src/main/resources/db/schema.sql
3. Configure the following environment variables:
Variable	Description
DATABASE_URL	PostgreSQL connection URL
DATABASE_USER	Database username
DATABASE_PASSWORD	Database password
Example connection URL:

jdbc:postgresql://localhost:5432/controlpresence

Make sure the PostgreSQL server is running before starting the application.
Clone the repository:
```
git clone https://github.com/Galaxy-385/control-presencia.git
```
Navigate to the project directory:
```
cd control-presencia
```
Run the application using Maven:
```
mvn clean javafx:run
```
The application will start with the JavaFX desktop interface.
To execute the automated test suite, run:
```
mvn clean test
```
The project uses JUnit 5 for testing domain models, business rules, application use cases and persistence components.

Tests that interact with PostgreSQL require a correctly configured database and the environment variables described above.
<!-- Add a dashboard screenshot here. -->
<!-- Add a people management screenshot here. -->
<!-- Add a working schedules screenshot here. -->
<!-- Add an attendance screenshot here. -->
<!-- Add a reports screenshot here. -->
<!-- Add a link to the project demonstration video here. -->
Developed as an academic project for the Computer Engineering degree at the University of Las Palmas de Gran Canaria (ULPGC).
