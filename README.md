# Employee Performance Management System

## Overview
Production-ready Spring Boot backend for Employee Performance Management.

## Tech Stack
- Java 17+
- Spring Boot 3.2.0
- Spring Data JPA (Hibernate)
- PostgreSQL / MySQL
- Maven
- Lombok
- Jakarta Validation

## Project Structure
```
employee-review/
├── src/main/java/com/employeemgmt/
│   ├── controller/          # REST API endpoints
│   │   └── EmployeeController.java
│   ├── dto/                 # Data Transfer Objects
│   │   ├── EmployeeDetailResponse.java
│   │   ├── EmployeeSearchRequest.java
│   │   └── EmployeeSearchResponse.java
│   ├── entity/              # JPA Entities
│   │   ├── Department.java
│   │   ├── Employee.java
│   │   ├── PerformanceReview.java
│   │   └── Project.java
│   ├── exception/           # Exception Handling
│   │   ├── ErrorResponse.java
│   │   ├── GlobalExceptionHandler.java
│   │   └── ResourceNotFoundException.java
│   ├── repository/          # Data Access Layer
│   │   ├── DepartmentRepository.java
│   │   ├── EmployeeRepository.java
│   │   ├── PerformanceReviewRepository.java
│   │   └── ProjectRepository.java
│   ├── service/             # Business Logic
│   │   ├── EmployeeService.java
│   │   └── EmployeeServiceImpl.java
│   ├── specification/       # JPA Specifications
│   │   └── EmployeeSpecification.java
│   └── EmployeeReviewApplication.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

## Database Schema

### Entities and Relationships

**Department** (departments)
- `id` (PK, BIGINT)
- `name` (VARCHAR, NOT NULL)
- `budget` (DECIMAL)
- Relations: One-to-Many with Employee, One-to-Many with Project

**Project** (projects)
- `id` (PK, BIGINT)
- `name` (VARCHAR, NOT NULL)
- `start_date` (DATE, NOT NULL)
- `end_date` (DATE)
- `department_id` (FK)
- Relations: Many-to-One with Department, Many-to-Many with Employee

**Employee** (employees)
- `id` (PK, BIGINT)
- `name` (VARCHAR, NOT NULL)
- `email` (VARCHAR, UNIQUE, NOT NULL, indexed, case-insensitive)
- `date_of_joining` (DATE, NOT NULL)
- `salary` (DECIMAL)
- `department_id` (FK)
- `manager_id` (FK, self-reference)
- Relations:
  - Many-to-One with Department
  - Self Many-to-One (manager)
  - Many-to-Many with Project (via employee_projects)
  - One-to-Many with PerformanceReview

**PerformanceReview** (performance_reviews)
- `id` (PK, BIGINT)
- `review_date` (DATE, NOT NULL, indexed)
- `score` (INTEGER, NOT NULL, 1-5, indexed)
- `review_comments` (TEXT)
- `employee_id` (FK, NOT NULL)
- Relations: Many-to-One with Employee

## API Endpoints

### 1. Search Employees
**POST** `/api/employees/search`

Filter employees by performance score, review date, department, and project.

**Request Body:**
```json
{
  "minScore": 3,
  "maxScore": 5,
  "reviewStartDate": "2023-01-01",
  "reviewEndDate": "2023-12-31",
  "departmentNames": ["Engineering", "Sales"],
  "projectNames": ["Project Alpha", "Project Beta"]
}
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@company.com",
    "dateOfJoining": "2020-05-15",
    "salary": 75000.00,
    "departmentName": "Engineering"
  }
]
```

### 2. Get Employee Details
**GET** `/api/employees/{id}`

Retrieve detailed employee information including department, projects, manager, and last 3 performance reviews.

**Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@company.com",
  "dateOfJoining": "2020-05-15",
  "salary": 75000.00,
  "department": {
    "id": 1,
    "name": "Engineering",
    "budget": 1000000.00
  },
  "manager": {
    "id": 2,
    "name": "Jane Smith",
    "email": "jane.smith@company.com"
  },
  "projects": [
    {
      "id": 1,
      "name": "Project Alpha",
      "startDate": "2023-01-01",
      "endDate": "2023-12-31"
    }
  ],
  "recentReviews": [
    {
      "id": 1,
      "reviewDate": "2023-12-01",
      "score": 5,
      "reviewComments": "Excellent performance"
    }
  ]
}
```

## Configuration

### Database Setup

**PostgreSQL (default):**
```yaml
spring.datasource.url: jdbc:postgresql://localhost:5432/employee_db
spring.datasource.username: postgres
spring.datasource.password: postgres
```

**MySQL (alternative):**
```yaml
spring.datasource.url: jdbc:mysql://localhost:3306/employee_db
spring.datasource.username: root
spring.datasource.password: root
spring.datasource.driver-class-name: com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect: org.hibernate.dialect.MySQLDialect
```

## Running the Application

### Prerequisites
- Java 17 or higher
- PostgreSQL 12+ or MySQL 8+
- Maven 3.6+

### Steps
1. Create database:
   ```sql
   CREATE DATABASE employee_db;
   ```

2. Update `application.yml` with your database credentials

3. Build the project:
   ```bash
   mvn clean install
   ```

4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

## Key Features

### JPA Specifications
Dynamic query building using Spring Data JPA Specifications for flexible employee filtering.

### Exception Handling
Global exception handler with structured error responses:
- `ResourceNotFoundException` → 404
- Validation errors → 400
- Generic exceptions → 500

### Validation
Jakarta Bean Validation annotations on entities and DTOs:
- Email format validation
- Required fields
- Positive numbers
- Score range (1-5)

### Email Normalization
Automatic email conversion to lowercase via JPA lifecycle callbacks.

### Performance Reviews
Automatically fetches and sorts the 3 most recent reviews by date.

## Architecture

### Layered Design
- **Controller**: REST endpoints, request/response handling
- **Service**: Business logic,DTO mapping
- **Repository**: Data access via Spring Data JPA
- **Specification**: Dynamic query criteria
- **Entity**: JPA entities with relationships
- **DTO**: Data Transfer Objects for API contracts
- **Exception**: Centralized error handling

### Design Principles
- Separation of concerns
- No business logic in controllers
- Service interfaces for abstraction
- DTOs to decouple API from entities
- Proper exception handling
- Clean package structure
