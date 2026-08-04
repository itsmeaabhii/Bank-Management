# Backend Integration Guide
### For the Spring Boot Team

This document describes **exactly what the Angular frontend expects** from the Spring Boot backend.  
If the backend follows this contract, everything will work automatically — no changes needed on the frontend.

---

## 1. Base URL

The frontend calls all APIs at:
```
http://localhost:8080/api
```

If your backend runs on a different port, update this line in **all 4 service files**:
```
private readonly API = 'http://localhost:8080/api';
```
Files to update: `auth.service.ts`, `customer.service.ts`, `employee.service.ts`, `transaction.service.ts`

---

## 2. CORS — MOST IMPORTANT

**This must be done or the browser will block every API call.**

The Angular app runs on `http://localhost:4200`.  
The Spring Boot backend must allow requests from that origin.

Add this to your Spring Boot main class or a config class:

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:4200")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

Or use the annotation on each controller:
```java
@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class CustomerController { ... }
```

---

## 3. Authentication Endpoints

### 3a. Employee Login
```
POST /api/auth/employee/login
```
**Request body:**
```json
{
  "email": "john@bank.com",
  "password": "secret123"
}
```
**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "role": "EMPLOYEE",
  "name": "John Doe"
}
```

---

### 3b. Employee Register
```
POST /api/auth/employee/register
```
**Request body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@bank.com",
  "password": "secret123"
}
```
**Response (200 OK):** Any success message or the created object.

---

### 3c. Customer Login
```
POST /api/auth/customer/login
```
**Request body:**
```json
{
  "email": "customer@email.com",
  "password": "secret123"
}
```
**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "role": "CUSTOMER",
  "name": "Jane Smith"
}
```

---

### 3d. Customer Self-Registration
```
POST /api/auth/customer/register
```
**Request body:**
```json
{
  "ssnId": "SSN-001",
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@email.com",
  "password": "secret123"
}
```
**Response (200 OK):** Any success message.

---

## 4. JWT Token — How the Frontend Sends It

After login, the frontend stores the JWT token and **automatically attaches it to every API request** as:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Your backend must validate this token on all protected endpoints (customers, employees, transactions).

---

## 5. Customer Endpoints

### Get All Customers
```
GET /api/customers
Authorization: Bearer <token>
```
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "ssnId": "SSN-001",
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane@email.com",
    "dateOfBirth": "1990-05-15",
    "bankAccountNo": "ACC-123456789",
    "aadharNo": "123456789012",
    "panNo": "ABCDE1234F"
  }
]
```

---

### Get Customer by ID
```
GET /api/customers/{id}
Authorization: Bearer <token>
```
**Response (200 OK):** Single customer object (same structure as above).

---

### Create Customer
```
POST /api/customers
Authorization: Bearer <token>
```
**Request body:**
```json
{
  "ssnId": "SSN-001",
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@email.com",
  "dateOfBirth": "1990-05-15",
  "bankAccountNo": "ACC-123456789",
  "aadharNo": "123456789012",
  "panNo": "ABCDE1234F"
}
```
**Response (200 OK):** Created customer object including auto-generated `id`.

---

### Update Customer
```
PUT /api/customers/{id}
Authorization: Bearer <token>
```
**Request body:** Same fields as Create.  
**Response (200 OK):** Updated customer object.

---

### Delete Customer
```
DELETE /api/customers/{id}
Authorization: Bearer <token>
```
**Response:** `200 OK` or `204 No Content`

---

## 6. Employee Endpoints

### Get All Employees
```
GET /api/employees
Authorization: Bearer <token>
```
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "employeeId": "EMP-001",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@bank.com",
    "dateOfBirth": "1985-03-20",
    "department": "Loans",
    "address": "123 Main Street, Mumbai, Maharashtra, 400001"
  }
]
```

---

### Get Employee by ID
```
GET /api/employees/{id}
Authorization: Bearer <token>
```
**Response:** Single employee object.

---

### Create Employee
```
POST /api/employees
Authorization: Bearer <token>
```
**Request body:**
```json
{
  "employeeId": "EMP-001",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@bank.com",
  "dateOfBirth": "1985-03-20",
  "department": "Loans",
  "address": "123 Main Street, Mumbai, Maharashtra, 400001"
}
```
**Response (200 OK):** Created employee object with `id`.

---

### Update Employee
```
PUT /api/employees/{id}
Authorization: Bearer <token>
```
**Request body:** Same fields as Create.  
**Response (200 OK):** Updated employee object.

---

### Delete Employee
```
DELETE /api/employees/{id}
Authorization: Bearer <token>
```
**Response:** `200 OK` or `204 No Content`

---

## 7. Transaction Endpoint

Transactions are **read-only** from the frontend — employees can only view them.

### Get All Transactions
```
GET /api/transactions
Authorization: Bearer <token>

# Optional filter by account number:
GET /api/transactions?accountNo=ACC-123456789
```
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "transactionId": "TXN-20240801-001",
    "accountNo": "ACC-123456789",
    "customerName": "Jane Smith",
    "type": "CREDIT",
    "amount": 50000.00,
    "charges": 25.00,
    "deductions": 10.00,
    "netAmount": 49965.00,
    "date": "2024-08-01",
    "description": "Salary Credit",
    "status": "SUCCESS"
  }
]
```

**Field constraints:**
- `type` must be one of: `CREDIT`, `DEBIT`, `TRANSFER`
- `status` must be one of: `SUCCESS`, `FAILED`, `PENDING`

---

## 8. Error Response Format

When something goes wrong (wrong credentials, validation error, etc.), respond with:
```json
{
  "message": "Invalid credentials"
}
```
The frontend reads `error.error.message` and displays it in the alert box.  
If the field is missing, it falls back to a generic message.

**HTTP status codes to use:**
| Situation | Status Code |
|---|---|
| Successful GET / POST / PUT | `200 OK` |
| Successful DELETE | `200 OK` or `204 No Content` |
| Bad request / Validation error | `400 Bad Request` |
| Wrong credentials | `401 Unauthorized` |
| Token missing / invalid | `401 Unauthorized` |
| Not found | `404 Not Found` |

---

## 9. Quick Integration Checklist

Before connecting the backend, make sure:

- [ ] Backend running on port `8080`
- [ ] CORS enabled for `http://localhost:4200`
- [ ] `/api/auth/employee/login` returns `{ token, role, name }`
- [ ] `/api/auth/customer/login` returns `{ token, role, name }`
- [ ] JWT validation on `/api/customers`, `/api/employees`, `/api/transactions`
- [ ] All field names in JSON match exactly (camelCase, as shown above)
- [ ] Error responses include a `message` field
- [ ] `type` in transactions is uppercase: `CREDIT` / `DEBIT` / `TRANSFER`
- [ ] `status` in transactions is uppercase: `SUCCESS` / `FAILED` / `PENDING`

---

## 10. Testing the Connection

Once the backend is running, open the browser to:
```
http://localhost:4200
```

1. Try logging in with an employee account → should go to Dashboard
2. If you see a **CORS error** in the browser console → fix the CORS config (Step 2)
3. If login succeeds but data doesn't load → check your JWT validation and API response format
