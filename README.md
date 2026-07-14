# Employee Management System with JWT Authentication

A production-ready Spring Boot REST API for managing employees with JWT-based authentication and role-based authorization.

---

## Project Overview

This project implements a complete Employee Management System built with **Spring Boot 3.x** and **Java 17+**. It features secure JWT authentication, full CRUD operations for employees, pagination, sorting, search capabilities, comprehensive validation, and Swagger API documentation.

---

## Features

### Authentication & Authorization
- User Registration with BCrypt password encryption
- User Login with JWT token generation
- JWT token validation and filtering
- Role-based authorization (`USER`, `ADMIN`)
- Stateless session management
- Custom `AuthenticationEntryPoint` for 401 responses
- CORS configuration

### Employee Management
- Create, Read, Update, Delete employees
- Pagination support (page number, page size)
- Sorting by any field (ascending/descending)
- Search employees by name (case-insensitive)
- Duplicate email validation on create and update

### Data Validation (Bean Validation)
- `@NotBlank` — Name, email, department, position
- `@Email` — Email format validation
- `@DecimalMin("0.01")` — Salary must be greater than zero
- `@PastOrPresent` — Date of joining cannot be in the future
- `@Size` — Username (3–50 chars), password (6–100 chars)

### Error Handling
- Global exception handler (`@RestControllerAdvice`)
- Proper HTTP status codes (400, 401, 403, 404, 409, 500)
- No stack traces exposed to clients
- Structured JSON error responses with timestamps

### API Documentation
- Swagger UI integrated via SpringDoc OpenAPI
- All endpoints documented with descriptions
- JWT Bearer auth scheme configured in Swagger

---

## Architecture

```
┌───────────────────────────────────────────────────────────┐
│                    Client (Postman / UI)                   │
└────────────────────────────┬──────────────────────────────┘
                             │
                             ▼
┌───────────────────────────────────────────────────────────┐
│                 JWT Authentication Filter                  │
│              (Validates Bearer token on requests)          │
└────────────────────────────┬──────────────────────────────┘
                             │
                             ▼
┌───────────────────────────────────────────────────────────┐
│                    Controller Layer                        │
│          AuthController  ·  EmployeeController             │
└────────────────────────────┬──────────────────────────────┘
                             │
                             ▼
┌───────────────────────────────────────────────────────────┐
│                     Service Layer                          │
│        AuthServiceImpl  ·  EmployeeServiceImpl             │
└────────────────────────────┬──────────────────────────────┘
                             │
                             ▼
┌───────────────────────────────────────────────────────────┐
│                   Repository Layer (JPA)                   │
│        UserRepository  ·  EmployeeRepository               │
└────────────────────────────┬──────────────────────────────┘
                             │
                             ▼
┌───────────────────────────────────────────────────────────┐
│                    MySQL Database                          │
└───────────────────────────────────────────────────────────┘
```

---

## Folder Structure

```
src/main/java/com/employee/
├── EmployeeManagementApplication.java      # Main entry point
├── config/
│   ├── SecurityConfig.java                 # Spring Security, CORS, BCrypt
│   └── OpenApiConfig.java                  # Swagger/OpenAPI configuration
├── controller/
│   ├── AuthController.java                 # Register & Login endpoints
│   └── EmployeeController.java             # Employee CRUD endpoints
├── dto/
│   └── EmployeeDto.java                    # Employee DTO with validation
├── entity/
│   ├── Employee.java                       # Employee JPA entity
│   ├── Role.java                           # USER/ADMIN enum
│   └── User.java                           # User JPA entity
├── exception/
│   ├── DuplicateResourceException.java     # 409 Conflict
│   ├── GlobalExceptionHandler.java         # Centralized error handling
│   └── ResourceNotFoundException.java      # 404 Not Found
├── mapper/
│   └── EmployeeMapper.java                 # Entity ↔ DTO conversion
├── repository/
│   ├── EmployeeRepository.java             # Employee data access
│   └── UserRepository.java                 # User data access
├── request/
│   ├── LoginRequest.java                   # Login request DTO
│   └── RegisterRequest.java                # Registration request DTO
├── response/
│   ├── ApiResponse.java                    # Generic API response wrapper
│   └── AuthResponse.java                   # Auth response with JWT
├── security/
│   ├── CustomUserDetailsService.java       # Database-backed user loading
│   ├── JwtAuthenticationEntryPoint.java    # 401 JSON response
│   └── JwtAuthenticationFilter.java        # JWT validation filter
├── service/
│   ├── AuthService.java                    # Auth service interface
│   └── EmployeeService.java               # Employee service interface
├── serviceImpl/
│   ├── AuthServiceImpl.java               # Auth business logic
│   └── EmployeeServiceImpl.java           # Employee business logic
└── util/
    └── JwtUtil.java                        # JWT token utilities
```

---

## Technology Stack

| Technology          | Version   |
|---------------------|-----------|
| Java                | 17+       |
| Spring Boot         | 3.3.5     |
| Spring Security     | 6.x       |
| Spring Data JPA     | 3.x       |
| Hibernate           | 6.x       |
| MySQL               | 8.x       |
| JWT (jjwt)          | 0.12.6    |
| Lombok              | 1.18.36   |
| Swagger (SpringDoc) | 2.6.0     |
| JUnit 5             | 5.x       |
| Mockito             | 5.x       |
| Maven               | 3.9+      |

---

## Database Setup

### Prerequisites
- MySQL 8.x installed and running

### Steps

1. **Create the database** (auto-created if using the default datasource URL):
   ```sql
   CREATE DATABASE IF NOT EXISTS employee_management;
   ```

2. **Configure credentials** in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:root}
   ```
   Or set environment variables `DB_USERNAME` and `DB_PASSWORD`.

3. **Tables are auto-generated** by Hibernate on startup.

4. **Optional — load sample data:**
   ```bash
   mysql -u root -p employee_management < src/main/resources/init.sql
   ```

---

## How to Run

### Prerequisites
- Java 17 or later (Java 21 recommended)
- Maven 3.9+
- MySQL 8.x running on `localhost:3306`

### Build and Run

```bash
# Clone the repository
git clone https://github.com/Shivampandey1710/employee-management-jwt.git
cd employee-management-jwt

# Set JAVA_HOME if needed (example for macOS with Temurin 21)
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home

# Build the project
mvn clean package

# Run the application
java -jar target/employee-management-jwt-1.0.0.jar

# Or run with Maven
mvn spring-boot:run
```

### Using Maven Wrapper (no Maven installation needed)
```bash
./mvnw clean package
./mvnw spring-boot:run
```

### Access Points
- **API Base URL:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

---

## Swagger URL

```
http://localhost:8080/swagger-ui.html
```

---

## API Documentation

### Authentication Endpoints (Public)

| Method | Endpoint              | Description               |
|--------|-----------------------|---------------------------|
| POST   | `/api/auth/register`  | Register a new user       |
| POST   | `/api/auth/login`     | Login and receive JWT      |

### Employee Endpoints (JWT Required)

| Method | Endpoint                  | Description                | Access    |
|--------|---------------------------|----------------------------|-----------|
| POST   | `/api/employees`          | Create employee            | USER/ADMIN|
| GET    | `/api/employees`          | Get all (paginated/sorted) | USER/ADMIN|
| GET    | `/api/employees/{id}`     | Get by ID                  | USER/ADMIN|
| GET    | `/api/employees/search`   | Search by name             | USER/ADMIN|
| PUT    | `/api/employees/{id}`     | Update employee            | USER/ADMIN|
| DELETE | `/api/employees/{id}`     | Delete employee            | ADMIN     |

### Request/Response Examples

#### Register
```json
POST /api/auth/register
{
  "username": "john",
  "password": "password123",
  "role": "USER"
}
```

#### Login
```json
POST /api/auth/login
{
  "username": "john",
  "password": "password123"
}

// Response
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "username": "john",
    "role": "USER",
    "message": "Login successful"
  }
}
```

#### Create Employee
```json
POST /api/employees
Authorization: Bearer <token>
{
  "name": "Rahul Sharma",
  "email": "rahul@company.com",
  "department": "Engineering",
  "position": "Senior Developer",
  "salary": 95000.00,
  "dateOfJoining": "2023-01-15"
}
```

#### Get All Employees (Paginated & Sorted)
```
GET /api/employees?page=0&size=10&sortBy=name&sortDir=asc
Authorization: Bearer <token>
```

#### Search by Name
```
GET /api/employees/search?name=Rahul&page=0&size=10
Authorization: Bearer <token>
```

---

## Postman Collection

Import `Employee_Management_JWT.postman_collection.json` into Postman.

**Usage:**
1. Register a user using the **Register User** request.
2. Login using the **Login** request — the JWT token is auto-saved.
3. All Employee API requests automatically use the saved token.

---

## Running Tests

```bash
# Set JAVA_HOME (if Maven defaults to an incompatible JDK)
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home

# Run all tests
mvn clean test

# Build the project (includes tests)
mvn clean package
```

**Test Summary:**
- Repository layer tests (JPA + H2): 14 tests
- Service layer tests (Mockito): 19 tests
- Controller integration tests (MockMvc): 9 tests
- Application context test: 1 test
- **Total: 43 tests**

---

## Interview Explanation

This project demonstrates:

1. **Clean Architecture** — Clear separation of concerns: Controller → Service → Repository layers with interfaces and implementations.
2. **SOLID Principles** — Interface-based services, single responsibility per class, constructor injection via Lombok.
3. **Security Best Practices** — Stateless JWT authentication, BCrypt(12) password hashing, role-based authorization, CORS configuration, no sensitive data in responses.
4. **Production Patterns** — Global exception handling, DTO pattern with mapper, Bean Validation, proper HTTP status codes, structured API responses with timestamps.
5. **Code Quality** — 43 unit/integration tests, SLF4J logging, no hardcoded secrets (env variable placeholders), clean package structure.
6. **API Design** — RESTful conventions, pagination + sorting, case-insensitive search, Swagger documentation with JWT auth.

---

## Future Improvements

- Add Spring Boot Actuator for health checks and monitoring
- Implement refresh token mechanism
- Add Docker and Docker Compose support
- Integrate CI/CD pipeline (GitHub Actions)
- Add rate limiting for login attempts
- Implement audit logging (created/updated timestamps)
- Add caching with Redis
- Implement email notification service
- Add integration tests with TestContainers
- Implement API versioning

---

## License

This project is licensed under the MIT License.
