# Company CRM - Spring Boot 3 Project

A comprehensive CRM system built with **Spring Boot 3**, **Java 21**, and featuring clean architecture with JWT authentication.

## Project Overview

Company CRM is a modern, enterprise-grade Customer Relationship Management system designed to manage companies, contacts, and users with robust security features.

## Technology Stack

- **Java 21** - Latest Java version
- **Spring Boot 3** - Latest Spring framework
- **Spring Web** - RESTful API development
- **Spring Data JPA** - Data persistence
- **Spring Security** - Authentication and authorization
- **MySQL 8.0** - Database
- **JWT** - Token-based authentication
- **Lombok** - Code generation
- **Jakarta EE** - Java EE standards

## Project Architecture

```
com.companycrm
├── controller       # REST API Controllers
├── service         # Business Logic Services
├── repository      # Data Access Layer (JPA Repositories)
├── entity          # JPA Entities
├── dto             # Data Transfer Objects
├── config          # Configuration Classes
├── security        # Security Components (JWT)
├── exception       # Custom Exceptions & Global Error Handler
└── util            # Utility Classes
```

## Package Structure

### **Controller Package** - REST Endpoints
- `AuthController` - Authentication endpoints (login, register)
- `UserController` - User management endpoints
- `CompanyController` - Company management endpoints
- `HealthController` - Health check endpoint

### **Service Package** - Business Logic
- `AuthService` - Authentication and authorization logic
- `UserService` - User CRUD operations
- `CompanyService` - Company CRUD operations

### **Repository Package** - Data Access
- `UserRepository` - JPA repository for User entity
- `CompanyRepository` - JPA repository for Company entity

### **Entity Package** - Domain Models
- `User` - User entity with roles (ADMIN, MANAGER, USER)
- `Company` - Company entity with business details

### **DTO Package** - Data Transfer Objects
- `UserDto` - User data transfer object
- `CompanyDto` - Company data transfer object
- `AuthRequest` - Login request DTO
- `AuthResponse` - Login response DTO

### **Security Package** - JWT Authentication
- `JwtTokenProvider` - JWT token generation and validation
- `JwtAuthenticationFilter` - JWT authentication filter

### **Config Package** - Configuration
- `SecurityConfig` - Spring Security configuration with JWT

### **Exception Package** - Error Handling
- `GlobalExceptionHandler` - Central exception handler
- `ResourceNotFoundException` - Resource not found exception
- `DuplicateResourceException` - Duplicate resource exception
- `ErrorResponse` - Standard error response DTO

### **Util Package** - Utilities
- `ResponseEntity` - Standard API response wrapper

## API Endpoints

### Authentication Endpoints
```
POST   /api/auth/login           - User login
POST   /api/auth/register        - User registration
```

### User Endpoints
```
GET    /api/v1/users             - Get all users
GET    /api/v1/users/{id}        - Get user by ID
PUT    /api/v1/users/{id}        - Update user
DELETE /api/v1/users/{id}        - Delete user
```

### Company Endpoints
```
POST   /api/v1/companies         - Create company
GET    /api/v1/companies         - Get all companies
GET    /api/v1/companies/{id}    - Get company by ID
GET    /api/v1/companies/active/list - Get active companies
GET    /api/v1/companies/search?name=value - Search companies
PUT    /api/v1/companies/{id}    - Update company
DELETE /api/v1/companies/{id}    - Delete company
```

### Health Check
```
GET    /api/health               - Check API health status
```

## Dependencies

- `spring-boot-starter-web` - Web framework
- `spring-boot-starter-data-jpa` - JPA support
- `spring-boot-starter-security` - Security framework
- `spring-boot-starter-validation` - Validation
- `mysql-connector-java` - MySQL driver
- `projectlombok` - Lombok for code generation
- `jjwt` - JWT authentication

## Database Setup

Create MySQL database:
```sql
CREATE DATABASE company_crm;
USE company_crm;
```

Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/company_crm
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

## Build & Run

### Build Project
```bash
mvn clean install
```

### Run Project
```bash
mvn spring-boot:run
```

### Access Application
- API: http://localhost:8080/api
- Health: http://localhost:8080/api/health

## JWT Authentication

To access protected endpoints:

1. **Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password"}'
```

2. **Use token for subsequent requests**
```bash
curl -X GET http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer <token>"
```

## Error Handling

The application includes comprehensive error handling:

- `400` - Bad Request (Validation errors)
- `401` - Unauthorized (Invalid credentials)
- `404` - Not Found (Resource not found)
- `409` - Conflict (Duplicate resource)
- `500` - Internal Server Error

## Features

✅ JWT-based Authentication
✅ User Management
✅ Company Management
✅ Contact Management
✅ Role-based Access Control (ADMIN, MANAGER, USER)
✅ Global Exception Handling
✅ Data Validation
✅ Clean Architecture
✅ Repository Pattern
✅ Service Layer Pattern
✅ DTO Pattern
✅ Lombok for cleaner code

## Configuration Properties

Key configuration in `application.properties`:

```properties
# JWT Configuration
app.jwt.secret=your_jwt_secret_key_here_must_be_at_least_256_bits_long_for_security
app.jwt.expiration=86400000

# Server
server.port=8080
server.servlet.context-path=/api

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/company_crm
spring.jpa.hibernate.ddl-auto=update

# Logging
logging.level.com.companycrm=DEBUG
```

## Future Enhancements

- [ ] Add Swagger/OpenAPI documentation
- [ ] Implement pagination and sorting
- [ ] Add caching layer (Redis)
- [ ] Email notification system
- [ ] Audit logging
- [ ] File upload functionality
- [ ] Dashboard and reporting
- [ ] Mobile app support
- [ ] Advanced search and filtering
- [ ] Activity tracking

## Contributing

Follow the clean architecture principles and ensure:
- Code passes all tests
- DTOs are used for API contracts
- Services contain business logic
- Repositories handle data access
- Controllers are thin and delegate to services

## License

This project is licensed under the MIT License.

## Support

For issues and questions, please create an issue in the repository.
