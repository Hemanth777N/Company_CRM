# API Documentation - Company CRM

## Base URL
```
http://localhost:8080/api
```

## Authentication
All endpoints (except `/auth/*` and `/health`) require a Bearer token in the Authorization header:
```
Authorization: Bearer <JWT_TOKEN>
```

---

## Authentication Endpoints

### 1. Login
**POST** `/auth/login`

Login user and receive JWT token.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "USER"
  },
  "timestamp": 1686581234567
}
```

---

### 2. Register
**POST** `/auth/register`

Register a new user account.

**Request Body:**
```json
{
  "email": "newuser@example.com",
  "firstName": "Jane",
  "lastName": "Smith",
  "phoneNumber": "+1234567890"
}
```

**Query Parameters:**
- `password` (required): User password

**Response (201 Created):**
```json
{
  "code": 201,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "email": "newuser@example.com",
    "firstName": "Jane",
    "lastName": "Smith",
    "role": "USER"
  },
  "timestamp": 1686581234567
}
```

---

## User Endpoints

### 3. Get All Users
**GET** `/v1/users`

Retrieve all users (Admin only).

**Headers:**
```
Authorization: Bearer <TOKEN>
```

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "email": "user@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "role": "USER",
      "enabled": true,
      "phoneNumber": "+1234567890"
    }
  ],
  "timestamp": 1686581234567
}
```

---

### 4. Get User by ID
**GET** `/v1/users/{id}`

Retrieve user details by ID.

**Path Parameters:**
- `id` (required): User ID

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "USER",
    "enabled": true,
    "phoneNumber": "+1234567890"
  },
  "timestamp": 1686581234567
}
```

---

### 5. Update User
**PUT** `/v1/users/{id}`

Update user information.

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Smith",
  "phoneNumber": "+9876543210"
}
```

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "User updated successfully",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Smith",
    "role": "USER",
    "enabled": true,
    "phoneNumber": "+9876543210"
  },
  "timestamp": 1686581234567
}
```

---

### 6. Delete User
**DELETE** `/v1/users/{id}`

Delete user account.

**Response (204 No Content)**

---

## Company Endpoints

### 7. Create Company
**POST** `/v1/companies`

Create a new company.

**Request Body:**
```json
{
  "name": "Acme Corporation",
  "registrationNumber": "REG123456",
  "email": "info@acme.com",
  "phone": "+1234567890",
  "website": "https://acme.com",
  "description": "Leading technology company",
  "industry": "Technology",
  "address": "123 Tech Street",
  "city": "San Francisco",
  "state": "CA",
  "country": "USA",
  "zipCode": "94105"
}
```

**Response (201 Created):**
```json
{
  "code": 201,
  "message": "Company created successfully",
  "data": {
    "id": 1,
    "name": "Acme Corporation",
    "registrationNumber": "REG123456",
    "email": "info@acme.com",
    "phone": "+1234567890",
    "website": "https://acme.com",
    "description": "Leading technology company",
    "industry": "Technology",
    "address": "123 Tech Street",
    "city": "San Francisco",
    "state": "CA",
    "country": "USA",
    "zipCode": "94105",
    "active": true
  },
  "timestamp": 1686581234567
}
```

---

### 8. Get All Companies
**GET** `/v1/companies`

Retrieve all companies.

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "name": "Acme Corporation",
      "active": true
    }
  ],
  "timestamp": 1686581234567
}
```

---

### 9. Get Company by ID
**GET** `/v1/companies/{id}`

Retrieve company details by ID.

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": 1,
    "name": "Acme Corporation",
    "registrationNumber": "REG123456",
    "email": "info@acme.com",
    "phone": "+1234567890",
    "website": "https://acme.com",
    "description": "Leading technology company",
    "industry": "Technology",
    "address": "123 Tech Street",
    "city": "San Francisco",
    "state": "CA",
    "country": "USA",
    "zipCode": "94105",
    "active": true
  },
  "timestamp": 1686581234567
}
```

---

### 10. Get Active Companies
**GET** `/v1/companies/active/list`

Retrieve only active companies.

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "name": "Acme Corporation",
      "active": true
    }
  ],
  "timestamp": 1686581234567
}
```

---

### 11. Search Companies
**GET** `/v1/companies/search?name=Acme`

Search companies by name.

**Query Parameters:**
- `name` (required): Company name to search

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "name": "Acme Corporation"
    }
  ],
  "timestamp": 1686581234567
}
```

---

### 12. Update Company
**PUT** `/v1/companies/{id}`

Update company information.

**Request Body:**
```json
{
  "name": "Acme Corporation Updated",
  "email": "newemail@acme.com",
  "active": true
}
```

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Company updated successfully",
  "data": {
    "id": 1,
    "name": "Acme Corporation Updated",
    "email": "newemail@acme.com",
    "active": true
  },
  "timestamp": 1686581234567
}
```

---

### 13. Delete Company
**DELETE** `/v1/companies/{id}`

Delete company.

**Response (204 No Content)**

## Health Check

### 14. Check API Health
**GET** `/health`

Check if API is running.

**Response (200 OK):**
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "status": "UP",
    "message": "Company CRM API is running"
  },
  "timestamp": 1686581234567
}
```

---

## Error Responses

### 400 - Bad Request
```json
{
  "timestamp": "2023-06-13T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed",
  "validationErrors": {
    "email": "Email should be valid",
    "firstName": "First name is required"
  },
  "path": "/api/v1/users"
}
```

### 401 - Unauthorized
```json
{
  "timestamp": "2023-06-13T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid credentials",
  "path": "/api/auth/login"
}
```

### 404 - Not Found
```json
{
  "timestamp": "2023-06-13T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 999",
  "path": "/api/v1/users/999"
}
```

### 409 - Conflict
```json
{
  "timestamp": "2023-06-13T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Email already exists: user@example.com",
  "path": "/api/auth/register"
}
```

### 500 - Internal Server Error
```json
{
  "timestamp": "2023-06-13T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/v1/users"
}
```

---

## Example Usage

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@acme.com",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890"
  }' \
  -G --data-urlencode 'password=SecurePassword123!'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@acme.com",
    "password": "SecurePassword123!"
  }'
```

### 3. Create Company (with token)
```bash
curl -X POST http://localhost:8080/api/v1/companies \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "name": "Tech Solutions Inc",
    "email": "info@techsolutions.com",
    "industry": "Technology"
  }'
```

## Notes

- All timestamps are in milliseconds (Unix epoch)
- Pagination support can be added to list endpoints
- JWT token expiration is set to 24 hours by default
- Ensure database is running before starting the application
- Use HTTPS in production
