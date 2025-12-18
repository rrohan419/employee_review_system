# Spring Boot Backend - Quick Reference

## Build Commands

### Using Build Script (Recommended)
```bash
./build.sh
```

### Manual Build
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn clean install -DskipTests
```

### Run Application
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
mvn spring-boot:run
```

## API Endpoints

### Search Employees
```bash
curl -X POST http://localhost:8080/api/employees/search \
  -H "Content-Type: application/json" \
  -d '{
    "minScore": 3,
    "maxScore": 5,
    "departmentNames": ["Engineering"],
    "reviewStartDate": "2023-01-01",
    "reviewEndDate": "2023-12-31"
  }'
```

### Get Employee Details
```bash
curl http://localhost:8080/api/employees/1
```

## Database Setup

### PostgreSQL
```sql
CREATE DATABASE employee_db;
```

Update `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/employee_db
    username: postgres
    password: yourpassword
```

### MySQL
```sql
CREATE DATABASE employee_db;
```

Update `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/employee_db
    username: root
    password: yourpassword
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
```

## Important Notes

- **Java Version**: Use Java 21 (set via JAVA_HOME)
- **Port**: Application runs on port 8080
- **DDL**: Set to `update` for development (schema auto-created)
- **Logging**: SQL queries logged to console (DEBUG level)
