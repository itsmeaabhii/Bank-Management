# National Bank Management UI

**Angular 19.2.25 frontend** for the National Bank Management System.  
Backend: Spring Boot 4.0.1 · Java 17 · API Base: `http://localhost:8080/api`

---

## Project Structure Overview

```
bank-management-ui/
├── src/
│   ├── index.html
│   ├── main.ts
│   ├── styles.css
│   └── app/
│       ├── app.component.ts / .html / .css
│       ├── app.config.ts
│       ├── app.routes.ts
│       ├── core/
│       │   ├── guards/
│       │   │   └── auth.guard.ts
│       │   ├── interceptors/
│       │   │   └── auth.interceptor.ts
│       │   ├── models/
│       │   │   ├── customer.model.ts
│       │   │   ├── employee.model.ts
│       │   │   └── transaction.model.ts
│       │   └── services/
│       │       ├── auth.service.ts
│       │       ├── customer.service.ts
│       │       ├── employee.service.ts
│       │       └── transaction.service.ts
│       ├── layout/
│       │   ├── navbar/
│       │   │   ├── navbar.component.ts / .html / .css
│       │   └── sidebar/
│       │       ├── sidebar.component.ts / .html / .css
│       └── pages/
│           ├── auth/
│           │   ├── login/
│           │   │   └── login.component.ts / .html / .css
│           │   ├── register/
│           │   │   └── register.component.ts / .html / .css
│           │   └── customer-login/
│           │       └── customer-login.component.ts / .html / .css
│           ├── dashboard/
│           │   └── dashboard.component.ts / .html / .css
│           ├── customers/
│           │   ├── customer-list/
│           │   │   └── customer-list.component.ts / .html / .css
│           │   └── customer-form/
│           │       └── customer-form.component.ts / .html / .css
│           ├── employees/
│           │   ├── employee-list/
│           │   │   └── employee-list.component.ts / .html / .css
│           │   └── employee-form/
│           │       └── employee-form.component.ts / .html / .css
│           └── transactions/
│               └── transactions.component.ts / .html / .css
├── angular.json
├── package.json
├── tsconfig.json
├── README.md          ← This file
└── COMMANDS.md        ← How to run the project
```

---

## File-by-File Explanation

---

### Root Source Files

#### `src/index.html`
The single HTML entry page of the entire Angular app. The browser loads this file first. It contains the `<app-root>` tag where Angular mounts the whole application. It also links the **Inter** Google Font used across all pages.

#### `src/main.ts`
The JavaScript entry point. It calls `bootstrapApplication()` to start the Angular app using the root `AppComponent` and the configuration defined in `app.config.ts`. This is the file Angular's build system starts from.

#### `src/styles.css`
The **global stylesheet** for the entire application. It defines:
- CSS custom properties (variables) for colors, shadows, border-radius, fonts
- The bank's color scheme: **navy blue** (`#1a3c5e`) as primary, **gold** (`#c8a84b`) as accent
- Reusable utility classes: `.btn`, `.form-control`, `.card`, `.data-table`, `.badge`, `.alert`, `.stat-card`, `.page-header`, `.app-shell`, `.page-content`  
These classes are used across all components, so styles don't need to be repeated.

---

### App Root Files (`src/app/`)

#### `app.component.ts`
The **root component** of the app. It injects `AuthService` and checks whether the user is logged in. Based on that, the template decides which layout to show.

#### `app.component.html`
Controls the **top-level layout**:
- If the user **is logged in**: shows the full shell — sidebar on the left + top navbar + page content with `<router-outlet>` in the middle.
- If the user **is not logged in**: shows only a bare `<router-outlet>` (so the login/register pages appear full-screen with no sidebar).

#### `app.component.css`
Intentionally empty — the layout is handled by global `styles.css`.

#### `app.config.ts`
The Angular application **configuration provider**. It sets up:
- `provideRouter(routes)` — activates client-side routing
- `provideHttpClient(withInterceptors([authInterceptor]))` — enables HTTP calls and registers the JWT interceptor so every API request automatically gets the Bearer token attached

#### `app.routes.ts`
Defines **all URL routes** in the application. Each page component is **lazy-loaded** (loaded only when the user visits that route, not all at once). Routes are:
- `/` → redirects to `/auth/login`
- `/auth/login` → Employee login page
- `/auth/register` → Employee registration page
- `/customer/login` → Customer login page
- `/dashboard` → Dashboard (protected by `authGuard`)
- `/customers` → Customer list (protected)
- `/customers/add` → Add customer form (protected)
- `/customers/edit/:id` → Edit customer form (protected)
- `/employees` → Employee list (protected)
- `/employees/add` → Add employee form (protected)
- `/employees/edit/:id` → Edit employee form (protected)
- `/transactions` → Transaction processing page (protected)
- `**` → Catch-all, redirects to `/auth/login`

---

### Core Layer (`src/app/core/`)

This folder contains logic that is shared across the whole application: guards, interceptors, models, and services.

---

#### Guards · `core/guards/auth.guard.ts`
A **route guard** function (`authGuard`). Before Angular loads any protected page (dashboard, customers, employees, transactions), it runs this guard first. It checks if a JWT token exists in `localStorage`. If yes, it lets the navigation happen. If no, it redirects the user to `/auth/login`. This prevents unauthenticated users from accessing the portal.

---

#### Interceptors · `core/interceptors/auth.interceptor.ts`
An **HTTP interceptor** that runs automatically on every outgoing HTTP request made by the app. It reads the JWT token from `localStorage` and attaches it to the `Authorization` header as `Bearer <token>`. This means every API call to the Spring Boot backend is automatically authenticated — you don't have to add the token manually in each service.

---

#### Models (`core/models/`)

TypeScript **interface files** — they define the shape of data objects. They are not classes and have no logic; they just ensure type safety across the app.

##### `customer.model.ts`
Defines the `Customer` interface with fields:
- `id` (optional, assigned by backend)
- `ssnId` — Social Security Number ID
- `firstName`, `lastName`
- `email`
- `dateOfBirth`
- `bankAccountNo` — the customer's bank account number
- `aadharNo` — 12-digit Aadhar number
- `panNo` — PAN card number (format: ABCDE1234F)

##### `employee.model.ts`
Defines the `Employee` interface with fields:
- `id` (optional)
- `employeeId` — bank-assigned employee ID (e.g., EMP-001)
- `firstName`, `lastName`
- `email`
- `dateOfBirth`
- `department` — the bank department (e.g., Loans, HR, IT)
- `address`

##### `transaction.model.ts`
Defines the `Transaction` interface with fields:
- `transactionId`, `accountNo`, `customerName`
- `type` — `CREDIT`, `DEBIT`, or `TRANSFER`
- `amount`, `charges`, `deductions`, `netAmount`
- `date`, `description`
- `status` — `SUCCESS`, `FAILED`, or `PENDING`

---

#### Services (`core/services/`)

Services are **injectable classes** that handle all communication with the Spring Boot backend via HTTP. They are provided at the root level (available anywhere in the app).

##### `auth.service.ts`
Handles all **authentication** logic:
- `employeeLogin(req)` — calls `POST /api/auth/employee/login`, saves the JWT token, role, and name to `localStorage`
- `employeeRegister(req)` — calls `POST /api/auth/employee/register`
- `customerLogin(req)` — calls `POST /api/auth/customer/login`, saves session
- `isLoggedIn()` — checks if a token exists in `localStorage`
- `getRole()`, `getName()`, `getToken()` — returns stored session values
- `logout()` — clears `localStorage` and redirects to login page

##### `customer.service.ts`
Handles all **customer CRUD** API calls (covers US001–US004):
- `getAll()` — `GET /api/customers` — fetch all customers
- `getById(id)` — `GET /api/customers/{id}` — fetch one customer
- `create(customer)` — `POST /api/customers` — register a new customer
- `update(id, customer)` — `PUT /api/customers/{id}` — update customer details
- `delete(id)` — `DELETE /api/customers/{id}` — remove a customer

##### `employee.service.ts`
Handles all **employee CRUD** API calls (covers US005–US008):
- `getAll()` — `GET /api/employees`
- `getById(id)` — `GET /api/employees/{id}`
- `create(employee)` — `POST /api/employees`
- `update(id, employee)` — `PUT /api/employees/{id}`
- `delete(id)` — `DELETE /api/employees/{id}`

##### `transaction.service.ts`
Handles **transaction** data (read-only, employees only view transactions):
- `getAll(accountNo?)` — `GET /api/transactions` — optionally filtered by account number

---

### Layout Components (`src/app/layout/`)

These are **shared UI shell components** that appear on every page after login.

#### `layout/sidebar/`

##### `sidebar.component.ts`
The sidebar's logic. It holds the list of menu items (Dashboard, Customers, Employees, Transactions) with their routes and icons. It injects `AuthService` to display the logged-in user's name and initial, and to call `logout()` when the logout button is clicked.

##### `sidebar.component.html`
The sidebar's HTML. It renders:
- Bank logo + name at the top
- Navigation links using `routerLink` and `routerLinkActive` (highlights the active page in gold)
- User info (avatar with first letter, name, role) at the bottom
- A Logout button

##### `sidebar.component.css`
Styles the sidebar panel: navy blue background (`#1a3c5e`), white/muted text for menu items, gold color for the active item, and a logout button that turns red on hover.

---

#### `layout/navbar/`

##### `navbar.component.ts`
The top navigation bar's logic. It reads the current URL via `Router` and returns a human-readable page title (e.g., `/customers` → `"Customer Management"`). It also holds a `today` date object shown in the header.

##### `navbar.component.html`
Displays the top bar with: the current **page title** on the left, and the **current date/time** + **logged-in user's name** on the right.

##### `navbar.component.css`
Styles the 56px tall white top bar with a bottom border and subtle shadow.

---

### Pages (`src/app/pages/`)

---

#### Auth Pages (`pages/auth/`)

##### `auth/login/` — Employee Login

**`login.component.ts`**  
Contains a reactive form with `email` and `password` fields and validators. On submit, it calls `AuthService.employeeLogin()`. On success it navigates to `/dashboard`; on failure it shows an error message.

**`login.component.html`**  
Split-panel layout: left side is a dark navy **brand banner** (bank logo, name, feature list), right side is the **login form** with email, password, a Sign In button, and links to the register and customer login pages. Shows validation errors inline below each field.

**`login.component.css`**  
The two-panel layout (flex row), navy gradient for the left banner, light grey form section on the right.

---

##### `auth/register/` — Employee Registration

**`register.component.ts`**  
Reactive form with fields: First Name, Last Name, Email, Password, Confirm Password. Includes a cross-field validator to ensure both password fields match. On success, shows a success message and auto-redirects to login after 2 seconds.

**`register.component.html`**  
Same split-panel layout as login. The form uses a two-column grid for First Name and Last Name side by side. Shows inline validation for all fields including the password mismatch error.

**`register.component.css`**  
Same brand-panel + form-section layout as the login page.

---

##### `auth/customer-login/` — Customer Login

| Customer Login | `/customer/login` | Separate login portal for bank customers |
| Customer Register | `/customer/register` | Self-registration for new bank customers |

**`customer-login.component.ts`**  
Specifically for **bank customers** (not employees). Calls `AuthService.customerLogin()`. Functionally similar to employee login but hits a different API endpoint.

**`customer-login.component.html`**  
Same visual layout as the employee login. Has a link at the bottom to redirect back to the employee login portal.

**`customer-login.component.css`**  
Same split-panel styles as the other auth pages.

---

#### Dashboard Page (`pages/dashboard/`)

**`dashboard.component.ts`**  
On page load (`ngOnInit`), simultaneously fetches:
- Total number of customers from `CustomerService`
- Total number of employees from `EmployeeService`
- Recent transactions from `TransactionService` (takes the first 5), calculates total transaction volume

All errors are handled gracefully (shows 0 counts if backend is offline).

**`dashboard.component.html`**  
Shows:
- A welcome message with the logged-in user's name
- **Four stat cards**: Total Customers, Bank Employees, Recent Transactions count, Total Volume in INR
- **Quick Actions panel**: shortcut links to add/view customers, add/view employees, and view transactions
- **Recent Transactions table**: shows last 5 transactions with account no., type badge, amount, date, and status badge

**`dashboard.component.css`**  
Two-column grid for the quick-actions panel and the transactions table. Quick action links highlight on hover.

---

#### Customer Management (`pages/customers/`)

##### `customer-list/` — View All Customers (US002, US004)

**`customer-list.component.ts`**  
Loads all customers from the backend on init. Has a `search()` method that filters the displayed list client-side by name, email, SSN ID, or account number. Has a `delete(id)` method that shows a confirmation prompt, then calls the delete API and reloads the list.

**`customer-list.component.html`**  
Shows a page header with an **Add Customer** button. Below it, a card containing:
- A live **search bar** at the top
- A full **data table** with columns: #, SSN ID, Full Name, Email, Account No., Date of Birth, Aadhar No., PAN No., and an Actions column with Edit and Delete buttons
- Empty state message when no records exist

**`customer-list.component.css`**  
Minimal — uses global table styles.

---

##### `customer-form/` — Add / Edit Customer (US001, US003)

**`customer-form.component.ts`**  
A **dual-purpose form** component used for both creating and editing customers. It checks the route parameter (`/customers/add` vs `/customers/edit/:id`). If an `id` is found, it fetches that customer's data and pre-fills the form (edit mode). On submit, it calls either `create()` or `update()` accordingly, then navigates back to the list.

**`customer-form.component.html`**  
A card form with all **8 required fields** (from US001) laid out in a two-column grid:
- Row 1: SSN ID + Bank Account No.
- Row 2: First Name + Last Name
- Row 3: Email + Date of Birth
- Row 4: Aadhar No. + PAN No.

Each field has inline validation. The submit button label changes between "Register Customer" and "Update Customer" based on mode.

**`customer-form.component.css`**  
Styles the form action buttons row at the bottom.

---

#### Employee Management (`pages/employees/`)

##### `employee-list/` — View All Employees (US006, US008)

**`employee-list.component.ts`**  
Same pattern as customer list. Loads all employees, supports client-side search by name/email/ID/department, and handles deletion with confirmation.

**`employee-list.component.html`**  
A page header with **Add Employee** button, a search bar, and a data table with columns: #, Employee ID, Full Name, Email, Department (shown as a badge), Date of Birth, Address, and Actions (Edit / Delete).

**`employee-list.component.css`**  
Adds `max-width` + `text-overflow: ellipsis` to the address column to prevent it from making the table too wide.

---

##### `employee-form/` — Add / Edit Employee (US005, US007)

**`employee-form.component.ts`**  
Dual-purpose form (create + edit) for employees. Has a `departments` array used to populate the department dropdown. Reads the `:id` route param to decide create vs. edit mode.

**`employee-form.component.html`**  
A card form with all **7 required employee fields** (from US005):
- Row 1: Employee ID + Department (dropdown)
- Row 2: First Name + Last Name
- Row 3: Email + Date of Birth
- Row 4: Address (full-width textarea)

**`employee-form.component.css`**  
Styles the action buttons row and sets `resize: vertical` on the textarea.

---

#### Transactions Page (`pages/transactions/`)

**`transactions.component.ts`**  
Loads all transactions from the backend. Has three filters that work together:
- `search()` — filters by account number, customer name, or transaction ID
- `setType()` — filters by transaction type (CREDIT/DEBIT/TRANSFER)
- `setStatus()` — filters by status (SUCCESS/FAILED/PENDING)

Also computes live **summary totals**: total amount, total charges, total deductions from the filtered rows.

**`transactions.component.html`**  
Shows:
- **4 summary cards**: Total Volume, Total Charges, Total Deductions, Showing Records count
- A **filter bar** with a search input, type dropdown, and status dropdown
- A **detailed data table** with all columns: Transaction ID, Account No., Customer, Type, Amount, Charges, Deductions, Net Amount, Date, Status

**`transactions.component.css`**  
Styles the 4-column summary card grid, the filter bar, and monospace font for IDs.

---

## Technology Summary

| Technology | Version | Purpose |
|---|---|---|
| Angular | 19.2.25 | Frontend SPA framework |
| TypeScript | 5.x | Language |
| Angular Router | 19.2.25 | Client-side routing |
| Angular Reactive Forms | 19.2.25 | Form handling & validation |
| Angular HttpClient | 19.2.25 | REST API communication |
| Inter (Google Fonts) | — | Typography |

---

## Backend Connection

All API calls go to `http://localhost:8080/api`.  
The Spring Boot team must enable CORS for `http://localhost:4200`.
