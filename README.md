# Employee Management System with JWT Authentication

A production-ready Spring Boot REST API for managing employees with JWT-based authentication and role-based authorization.

## Project Overview

This project implements a complete Employee Management System built with **Spring Boot 3.x** and **Java 17**. It features secure JWT authentication, full CRUD operations for employees, pagination, sorting, search, comprehensive validation, and Swagger API documentation.

## Features

- **Authentication & Authorization**
  - User Registration with BCrypt password encryption
  - User Login with JWT token generation
  - JWT token validation and filtering
  - Role-based authorization (USER, ADMIN)
  - Stateless session management

- **Employee Management**
  - Create, Read, Update, Delete employees
  - Pagination support
  - Sorting by any field (ascending/descending)
  - Search employees by name (case-insensitive)

- **Data Validation**
  - Email format validation
  - Name cannot be blank
  - Salary must be greater than zero
  - Department is required
  - Date of joining cannot be in the future

- **Error Handling**
  - Global exception handler
  - Proper HTTP status codes
  - No stack traces exposed
  - Structured error responses

- **API Documentation**
  - Swagger UI integrated
  - All endpoints documented

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Client (Postman)                       │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                   JWT Authentication Filter                  │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                     Controller Layer                         │
│              (AuthController, EmployeeController)            │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                      Service Layer                           │
│            (AuthServiceImpl, EmployeeServiceImpl)            │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                    Repository Layer                           │
│           (UserRepository, EmployeeRepository)               │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                     MySQL Database                           │
└─────────────────────────────────────────────────────────────┘
```

## Folder Structure

```
src/main/java/com/employee/
├── EmployeeManagementApplication.java
├── config/
│   ├── SecurityConfig.java
│   └── OpenApiConfig.java
├── controller/
│   ├── AuthController.java
│   └── EmployeeController.java
├── dto/
│   └── EmployeeDto.java
├── entity/
│   ├── Employee.java
│   ├── Role.java
│   └── User.java
├── exception/
│   ├── DuplicateResourceException.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── mapper/
│   └── EmployeeMapper.java
├── repository/
│   ├── EmployeeRepository.java
│   └── UserRepository.java
├── request/
│   ├── LoginRequest.java
│   └── RegisterRequest.java
├── response/
│   ├── ApiResponse.java
│   └── AuthResponse.java
├── security/
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationEntryPoint.java
│   └── JwtAuthenticationFilter.java
├── service/
│   ├── AuthService.java
│   └── EmployeeService.java
├── serviceImpl/
│   ├── AuthServiceImpl.java
│   └── EmployeeServiceImpl.java
└── util/
    └── JwtUtil.java
```

## Technology Stack

| Technology        | Version |
|-------------------|---------|
| Java              | 17      |
| Spring Boot       | 3.3.5   |
| Spring Security   | 6.x     |
| Spring Data JPA   | 3.x     |
| Hibernate         | 6.x     |
| MySQL             | 8.x     |
| JWT (jjwt)        | 0.12.6  |
| Lombok            | Latest  |
| Swagger (OpenAPI) | 2.6.0   |
| JUnit 5           | Latest  |
| Mockito           | Latest  |
| Maven             | 3.9+    |

## Database Setup

### Prerequisites
- MySQL 8.x installed and running

### Steps

1. **Create the database:**
   ```sql
   CREATE DATABASE IF NOT EXISTS employee_management;
   ```

2. **Configure connection** in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/employee_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=root
   ```

3. **Tables are auto-generated** by Hibernate on startup (`spring.jpa.hibernate.ddl-auto=update`).

4. **Optional:** Run the SQL script for sample data:
   ```bash
   mysql -u root -p employee_management < src/main/resources/init.sql
   ```

## How to Run

### Prerequisites
- Java 17+
- Maven 3.9+
- MySQL 8.x

### Steps

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Shivampandey1710/employee-management-jwt.git
   cd employee-management-jwt
   ```

2. **Update database credentials** in `application.properties` if needed.

3. **Build the project:**
   ```bash
   mvn clean package
   ```

4. **Run the application:**
   ```bash
   java -jar target/employee-management-jwt-1.0.0.jar
   ```

   Or using Maven:
   ```bash
   mvn spring-boot:run
   ```

5. **Access the application:**
   - API Base URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`

## Swagger URL

```
http://localhost:8080/swagger-ui.html
```

## API Documentation

### Authentication Endpoints

| Method | Endpoint             | Description        | Access |
|--------|---------------------|--------------------|--------|
| POST   | `/api/auth/register` | Register new user  | Public |
| POST   | `/api/auth/login`    | Login & get token  | Public |

### Employee Endpoints (JWT Required)

| Method | Endpoint                    | Description              |
|--------|-----------------------------|--------------------------|
| POST   | `/api/employees`            | Create employee          |
| GET    | `/api/employees`            | Get all (paginated)      |
| GET    | `/api/employees/{id}`       | Get by ID                |
| GET    | `/api/employees/search`     | Search by name           |
| PUT    | `/api/employees/{id}`       | Update employee          |
| DELETE | `/api/employees/{id}`       | Delete employee          |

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

Response:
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

## Postman Collection

Import the file `Employee_Management_JWT.postman_collection.json` into Postman.

**Usage:**
1. Run **Register User** to create a user.
2. Run **Login** — the JWT token is auto-saved to the collection variable.
3. All Employee API requests automatically use the saved token.

## Running Tests

```bash
# Run all tests
mvn clean test

# Build the project (includes tests)
mvn clean package
```

## Interview Explanation

This project demonstrates:

1. **Clean Architecture** — Separation of concerns with distinct layers (Controller → Service → Repository).
2. **SOLID Principles** — Interfaces for services, single responsibility per class, dependency injection.
3. **Security Best Practices** — Stateless JWT authentication, BCrypt hashing, role-based access control.
4. **Production Patterns** — Global exception handling, DTO pattern, proper HTTP status codes, structured API responses.
5. **Code Quality** — Comprehensive unit tests, Bean Validation, Lombok to reduce boilerplate.
6. **API Design** — RESTful conventions, pagination, sorting, search, Swagger documentation.

## Future Improvements

- Add Spring Boot Actuator for health checks and monitoring
- Implement refresh token mechanism
- Add Docker and Docker Compose support
- Integrate CI/CD pipeline (GitHub Actions)
- Add rate limiting
- Implement audit logging
- Add caching with Redis
- Implement email notification service
- Add integration tests with TestContainers
- Implement CORS configuration for frontend integration

## License

This project is licensed under the MIT License.
