# UI Architecture & Complete File Explanation

This document provides an in-depth architectural breakdown and detailed explanation of **every single file, component, model, service, guard, interceptor, and data flow** in the **National Bank Management UI**.

---

## 🏛️ System Architecture & Data Flow Overview

```mermaid
graph TD
    User([User Browser]) --> UI[Angular 19 UI - Port 4200]
    UI --> Proxy[dev-server proxy.conf.json]
    Proxy -->|Requests /api/*| Backend[Spring Boot REST API - Port 8080]
    Backend --> DB[(H2 File Database)]

    subgraph "Angular Frontend Layers"
        UI --> Components[Standalone Pages & Layout]
        Components --> Services[RxJS Services]
        Services --> Interceptor[AuthInterceptor]
        Interceptor --> Guards[Auth & Role Guards]
    end
```

### Key Architectural Concepts
1. **Standalone Components**: All Angular 19 components are declared `standalone: true`, eliminating `NgModule` boilerplate.
2. **Generic API Wrapper (`ApiResponse<T>`)**: All Spring Boot responses return a uniform shape `{ success, message, data, timestamp }`. Frontend RxJS services unwrap `r.data` automatically.
3. **Stateless JWT Security**: Upon login, the backend issues a JWT token. `AuthInterceptor` intercepts every outgoing HTTP request and injects `Authorization: Bearer <token>`.
4. **Role-Based Navigation & Guards**: Routes and menu items adapt dynamically to `CUSTOMER`, `EMPLOYEE`, or `MANAGER` roles.

---

## 📁 Root & Configuration Files

| File | Description & Purpose |
| :--- | :--- |
| **`angular.json`** | Angular CLI configuration. Defines build targets, styles, assets, and binds `"proxyConfig": "proxy.conf.json"` to `ng serve`. |
| **`proxy.conf.json`** | Dev-server proxy configuration. Routes `/api/*` requests to `http://localhost:8080` without encountering CORS issues. |
| **`package.json`** | Project dependencies (`@angular/core`, `rxjs`, `zone.js`) and scripts (`"start": "ng serve --proxy-config proxy.conf.json"`). |
| **`tsconfig.json`** | TypeScript compiler configuration (ES2022 target, strict mode enabled). |
| **`src/index.html`** | Single HTML host page containing `<app-root></app-root>` and Google Fonts (`Inter`). |
| **`src/main.ts`** | Entry point that bootstraps `AppComponent` with `appConfig`. |
| **`src/styles.css`** | Global design system (color tokens, typography, alerts, buttons, tables, badges, and layout utility classes). |
| **`src/app/app.config.ts`** | Application providers: registers `provideRouter(routes)` and `provideHttpClient(withInterceptors([authInterceptor]))`. |
| **`src/app/app.routes.ts`** | Central routing map with role-based route guards (`authGuard`, `roleGuard`). |
| **`src/app/app.component.ts` / `.html`** | Root layout switcher: renders sidebar/navbar for authenticated routes or full-screen container for auth routes. |

---

## 🛡️ Core Infrastructure (`src/app/core/`)

### 1. Models (`src/app/core/models/`)

- **`api-response.model.ts`**:
  ```typescript
  export interface ApiResponse<T> {
    success: boolean;
    message: string;
    data: T;
    timestamp: string;
  }
  ```
  Matches the generic Spring Boot backend response envelope.

- **`customer.model.ts`**:
  Defines `Customer`, `AccountInfo`, `AccountType` (`SAVINGS` \| `CURRENT` \| `FIXED_DEPOSIT`), `AccountStatus` (`ACTIVE` \| `INACTIVE` \| `SUSPENDED` \| `CLOSED`), `CustomerCreateRequest`, and `CustomerUpdateRequest`.

- **`employee.model.ts`**:
  Defines `Employee`, `EmployeeCreateRequest` (username & password validation), and `EmployeeUpdateRequest`.

- **`transaction.model.ts`**:
  Defines `Transaction` entity, `TransactionType` (`DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`, `LOAN_DISBURSEMENT`, `LOAN_REPAYMENT`), `DepositRequest`, `WithdrawRequest`, and `TransferRequest`.

- **`loan.model.ts`**:
  Defines `Loan` entity, `LoanType` (`HOME`, `PERSONAL`, `EDUCATION`, `VEHICLE`, `BUSINESS`), `LoanStatus` (`PENDING`, `APPROVED`, `REJECTED`, `DISBURSED`), `LoanApplicationRequest`, `LoanApprovalRequest`, and `LoanRejectionRequest`.

---

### 2. Services (`src/app/core/services/`)

- **`auth.service.ts`**:
  Handles authentication for all 3 roles:
  - `employeeLogin(req)` → `POST /api/employee/login`
  - `customerLogin(req)` → `POST /api/customer/login`
  - `managerLogin(req)` → `POST /api/manager/login`
  - `verifyPassword(password)` → Validates entered password against active role backend login endpoint for payment security verification.
  - Stores JWT token, role label (`customer` \| `employee` \| `manager`), server role (`ROLE_EMPLOYEE`, etc.), username, and userId in `localStorage`. Provides `logout()`.

- **`custom-validators.ts` (`src/app/core/validators/`)**:
  Reusable reactive form validation rules:
  - `name()`: Enforces alphabetic characters (blocks numeric digits in First/Last Name).
  - `noFutureDate()`: Ensures Date of Birth cannot be selected in the future.
  - `aadhaar()`: Validates exactly 12 numeric digits for Aadhaar Number.
  - `phone()`: Validates exactly 10 numeric digits for Phone Number.
  - `pan()`: Validates uppercase alphanumeric format (`ABCDE1234F`).
  - `maxLoanAmount(2000000)`: Restricts maximum loan application & approval principal to ₹20 Lakhs (₹2,000,000).

- **`customer.service.ts`**:
  Handles customer CRUD operations for employees (`/api/employees/customers`): `getAll()`, `getById()`, `create()`, `update()`, `delete()`, `search(keyword)`.

- **`employee.service.ts`**:
  Handles employee management operations for managers (`/api/managers/employees`): `getAll()`, `getById()`, `create()`, `update()`, `delete()`.

- **`account.service.ts`**:
  Handles banking operations for customers (`/api/account`):
  - `getBalance()` → `GET /api/account/balance`
  - `deposit(req)` → `POST /api/account/deposit`
  - `withdraw(req)` → `POST /api/account/withdraw`
  - `transfer(req)` → `POST /api/account/transfer` (maps `targetAccountNumber` to `destinationAccountNumber`).

- **`transaction.service.ts`**:
  Fetches customer transaction history via `getMyTransactions()` → `GET /api/account/transactions`.

- **`loan.service.ts`**:
  Manages loan workflows:
  - Customer: `applyForLoan(req)`, `getMyLoans()`
  - Employee/Manager: `getAllLoans(status)`, `getLoanById(id)`, `approveLoan(id, req)`, `rejectLoan(id, req)`.

---

### 3. Guards & Interceptors (`src/app/core/guards/` & `interceptors/`)

- **`auth.interceptor.ts`**:
  Intercepts every outgoing HTTP request. Reads token from `localStorage` and appends `Authorization: Bearer <token>` header if logged in.
- **`auth.guard.ts`**:
  - `authGuard`: Ensures user is logged in; redirects to `/auth/login` if unauthenticated.
  - `roleGuard(requiredRole)`: Verifies if the logged-in user matches `requiredRole`; redirects unauthorized users to `/dashboard`.

---

## 🎨 Layout Components & Mobile Responsiveness (`src/app/layout/` & `styles.css`)

- **`navbar/` (`navbar.component.ts`, `.html`, `.css`)**:
  Top navigation bar displaying current page title, real-time date/time, logged-in username, and role badge.
- **`sidebar/` (`sidebar.component.ts`, `.html`, `.css`)**:
  Side navigation panel rendering dynamic links based on user role:
  - **Customer**: Dashboard, My Account, Transactions, My Loans.
  - **Employee**: Dashboard, Customers, Loan Review.
  - **Manager**: Dashboard, Customers, Employees, Loan Review.
  - **Mobile Mode (`<= 768px`)**: Automatically transforms into a top horizontal scrollable menu bar so page contents receive 100% full screen width.

---

## 📄 Application Pages (`src/app/pages/`)

### 1. Authentication Pages (`pages/auth/`)
- **`login/`**: Employee login page with username & password fields.
- **`customer-login/`**: Customer login page with email & password fields.
- **`manager-login/`**: Manager portal login page with username & password fields.
- **`register/` & `customer-register/`**: Information components clarifying that employee and customer accounts are provisioned via managers and employees respectively.

### 2. Dashboard (`pages/dashboard/`)
Role-aware dashboard page:
- **Customer view**: Displays account balance, total volume, quick banking actions, and recent transaction table.
- **Employee view**: Displays customer count, quick registration links, and loan review shortcuts.
- **Manager view**: Displays total customers count, active employees count, employee management links, and system-wide shortcuts.

### 3. Customer Management (`pages/customers/`)
- **`customer-list/`**: Table view of all registered customers with real-time search (name, SSN, email, account), balance formatting, account status badges (`ACTIVE`, `SUSPENDED`), and edit/delete actions.
- **`customer-form/`**: Reactive form with dual modes and granular error labels:
  - **Create Mode**: Requires SSN ID, Name (strictly alphabetic), Email, Password (with strict regex), DOB (non-future date), Address, Phone (10 numeric digits), Aadhar (12 numeric digits), PAN (format `ABCDE1234F`), Account Type, Status, and Opening Balance.
  - **Edit Mode**: Sparse update form for name, email, phone, address, and status.

### 4. Employee Management (`pages/employees/`)
- **`employee-list/`**: Manager-only view listing bank employees with username, role badge, creation date, and action buttons.
- **`employee-form/`**: Manager-only form for creating or updating employee login credentials (username & password).

### 5. Banking Account Operations & Password Confirmation (`pages/account/`)
Customer account portal featuring:
- Hero balance card displaying available balance and account number.
- Quick operation forms for **Deposit**, **Withdrawal**, and **Fund Transfer** to another customer account.
- **Security Confirmation Modal**: Triggers a password popup modal when initiating Deposit, Withdraw, or Transfer. Calls `authSvc.verifyPassword(password)` to authenticate credentials before processing funds.
- Embedded recent transactions table with real-time refresh.

### 6. Transactions Audit (`pages/transactions/`)
Comprehensive transaction history audit log with:
- Transaction type filter (`DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`, `LOAN_DISBURSEMENT`, `LOAN_REPAYMENT`).
- Full search functionality and volume summaries.

### 7. Loan Management (`pages/loans/`)
- **`my-loans.component`**: Customer loan panel to view status of existing loans and apply for new loans with a **₹20 Lakhs** max principal validation cap.
- **`loan-review.component`**: Employee & Manager loan review desk with status filtering (`PENDING`, `APPROVED`, `REJECTED`) and an interactive modal to set interest rate or rejection reasons, blocking approvals exceeding ₹20 Lakhs.

---

## 🔄 Complete User Workflow Traces

### Workflow 1: Customer Onboarding & Banking with Password Confirmation
1. **Manager** logs in at `/manager/login` (`manager123` / `Manager@12345`).
2. Manager goes to `/employees/add` and creates a new **Employee** account (`username`, `password`).
3. **Employee** logs in at `/auth/login` with created credentials.
4. Employee navigates to `/customers/add` and registers a **Customer** (filling SSN, Aadhar, PAN, initial balance ₹10,000). The backend automatically generates a 12-digit account number.
5. **Customer** logs in at `/customer/login` using their email and password.
6. Customer lands on `/dashboard`, views balance, goes to `/account`, fills Deposit/Transfer amount, clicks submit, types their password in the **Security Confirmation Modal**, and confirms authorization.

### Workflow 2: Loan Application & Approval Cap
1. **Customer** navigates to `/my-loans` and submits a loan application for ₹500,000 for 12 months. Applications exceeding ₹20 Lakhs are blocked with error `"Loan amount cannot exceed ₹20,000,000 (20 Lakhs)"`.
2. **Employee / Manager** opens `/loans` (Loan Review Desk), views the pending loan application, clicks **Approve**, enters interest rate (e.g. 9.5%), and confirms.
3. Backend approves the loan, calculates monthly EMI, and disburses funds directly into the Customer's bank account.
4. Customer checks `/account` and sees their balance updated along with a `LOAN_DISBURSEMENT` transaction entry.
