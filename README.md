# Insurance Policy Management System

A full-stack web application for managing insurance policies with CRUD operations, built using Java, Spring Boot, MySQL, HTML, CSS, and JavaScript.

## Features

- **CRUD Operations**: Create, Read, Update, Delete insurance policies
- **Search & Filter**: Search by policy holder name and filter by status
- **Validation**: Client-side and server-side validation
- **Responsive UI**: Bootstrap-based responsive design
- **Visual Indicators**: Expired policies are highlighted in red
- **REST API**: RESTful API endpoints for all operations
- **Database Persistence**: MySQL database integration with JPA

## Technologies Used

- **Backend**: Java 17, Spring Boot, Spring Data JPA
- **Database**: MySQL
- **Frontend**: HTML5, CSS3, JavaScript (ES6), Bootstrap 5
- **Build Tool**: Maven

## Prerequisites

- Java 17 or higher
- MySQL Server
- Maven (or use Maven Wrapper)

## Setup Instructions

### 1. Database Setup

1. Install and start MySQL Server
2. Create a database named `insurance_db`
3. Update the database credentials in `src/main/resources/application.properties` if needed:
   ```
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

### 2. Build and Run

1. Clone or download the project
2. Navigate to the project directory
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Open your browser and go to `http://localhost:8080`

### 3. Alternative: Run Console Version

To run the console-based version:
```bash
java -cp target/classes com.insurance.insurance_system.ConsoleInsuranceSystem
```

## API Endpoints

- `GET /api/policies` - Get all policies
- `GET /api/policies/{id}` - Get policy by ID
- `POST /api/policies` - Create new policy
- `PUT /api/policies/{id}` - Update policy
- `DELETE /api/policies/{id}` - Delete policy
- `GET /api/policies/search?name={name}` - Search by name
- `GET /api/policies/filter?status={status}` - Filter by status

## Policy Fields

- Policy ID (Auto-generated)
- Policy Holder Name (Required)
- Policy Type (LIFE, HEALTH, VEHICLE, PROPERTY)
- Premium Amount (Required, > 0)
- Start Date (Required)
- End Date (Required)
- Policy Status (ACTIVE, EXPIRED, CANCELLED)
- Created Date & Time (Auto-generated)

## Usage

1. **Add Policy**: Fill the form and click "Add Policy"
2. **View Policies**: All policies are displayed in the table
3. **Edit Policy**: Click "Edit" button on any policy row
4. **Delete Policy**: Click "Delete" button (with confirmation)
5. **Search**: Enter name in search box and click "Search"
6. **Filter**: Select status from dropdown to filter policies

## Validation Rules

- Policy Holder Name: Cannot be empty
- Policy Type: Must be selected
- Premium Amount: Must be greater than 0
- Start Date: Cannot be after End Date
- Status is automatically set based on dates (Expired if End Date < Today)

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/insurance/insurance_system/
│   │       ├── InsuranceSystemApplication.java
│   │       ├── ConsoleInsuranceSystem.java
│   │       ├── controller/
│   │       │   ├── PolicyController.java
│   │       │   └── WebController.java
│   │       ├── entity/
│   │       │   ├── Policy.java
│   │       │   ├── PolicyType.java
│   │       │   └── PolicyStatus.java
│   │       ├── repository/
│   │       │   └── PolicyRepository.java
│   │       └── service/
│   │           └── PolicyService.java
│   └── resources/
│       ├── application.properties
│       └── static/
│           ├── index.html
│           ├── styles.css
│           └── app.js
└── test/
    └── java/
        └── com/insurance/insurance_system/
            └── InsuranceSystemApplicationTests.java
```