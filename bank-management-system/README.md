# Bank Management System — Backend

Enterprise-style Spring Boot backend for a two-role (Employee / Customer) bank
management system, built per the sprint spec: JWT security, layered
architecture, DTOs, global exception handling, and full CRUD + transaction
flows.

## Tech Stack
- Java 21, Spring Boot 4.0.7
- Spring Web, Spring Data JPA, Spring Security, Spring Validation
- H2 (file-based, persists in `./data/bankdb`)
- Lombok, JJWT 0.13.0 (JWT)
- Maven

## Running it

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. On first boot, `DataInitializer`
seeds a default Manager and a default Employee so you can log in immediately:

| Role     | Username      | Password         |
|----------|---------------|------------------|
| Manager  | `manager123`  | `Manager@12345`  |
| Employee | `admin1234`   | `Admin@12345`    |

**Role hierarchy**: Manager sits above both Employee and Customer, with its
own login (`/api/manager/login`) and its own table — a fully separate role,
not just a flag on the Employee table. Manager can:
- Fully manage Employee accounts via `/api/managers/employees/**` (create,
  list, get, update username/password, delete). This is now the only way
  employees get created — there's still no self-registration.
- Do everything an Employee can do with Customers — Manager is authorized on
  the same `/api/employees/customers/**` endpoints Employees use, so there's
  no separate customer-management API to duplicate.

**Loans**: Customer applies → sits `PENDING` → either an Employee or a
Manager approves or rejects it (identical authority — no split by loan size).
- `POST /api/customer/loans/apply` (Customer) — loan type, principal, tenure
  (months), optional purpose.
- `GET /api/customer/loans` (Customer) — their own application history.
- `GET /api/loans?status=PENDING` (Employee or Manager) — list all, optional
  status filter.
- `GET /api/loans/{id}` (Employee or Manager) — one application.
- `PUT /api/loans/{id}/approve` (Employee or Manager) — reviewer sets the
  interest rate here (annual %, manual entry — no auto-pricing by loan type).
  This calculates the EMI, credits the principal straight into the customer's
  account, and logs it as a `LOAN_DISBURSEMENT` transaction, all in one call.
- `PUT /api/loans/{id}/reject` (Employee or Manager) — requires a reason.
- Only a `PENDING` loan can be approved or rejected — trying either on an
  already-decided loan returns a clean `400`.

H2 console (dev only): `http://localhost:8080/h2-console`
JDBC URL: `jdbc:h2:file:./data/bankdb`, user `sa`, empty password.

## Typical flow (Postman / curl)

1. **Employee login** → `POST /api/employee/login` with the seeded credentials.
   Copy the `token` from the response.
2. **Create a customer** → `POST /api/employees/customers` with header
   `Authorization: Bearer <employee token>` and a body containing the
   customer + account fields (see `CustomerCreateRequest`).
3. **Customer login** → `POST /api/customer/login` with the email/password
   you just created.
4. Use the customer token as a `Bearer` header for `/api/customer/profile`
   and all `/api/account/**` endpoints (balance, deposit, withdraw, transfer,
   transactions).

## Business rules implemented
- Withdrawals: minimum ₹1000 per transaction; balance can never drop below ₹500.
- Transfers: same-account transfers blocked; destination must exist; sender's
  balance can never drop below ₹500; both legs (debit + credit) are logged as
  separate transaction rows.
- Uniqueness enforced at the service layer (checked before insert, so you get
  a clean `409 Conflict` with a message instead of a raw DB constraint error):
  SSN, email, phone, Aadhar, PAN, account number.
- Employees can never modify SSN, PAN, Aadhar, or account number — those
  fields aren't even present on `CustomerUpdateRequest`.
- Customers can only edit email, phone, and address on their own profile.

## Notes / assumptions made during design
- **Auth**: stateless JWT (per your choice). Logout endpoints exist for API
  symmetry but there's no server-side session to invalidate — the client just
  discards the token. If you want real server-side revocation later, add a
  token-blacklist table and check it in `JwtAuthenticationFilter`.
- **Customer login identifier**: email + password (the spec didn't give
  customers a separate username field).
- **Account provisioning**: account number is randomly generated server-side
  (`AccountNumberGenerator`, 12 digits, checked for uniqueness) and IFSC code
  is a fixed constant for the whole bank (`BankConstants.IFSC_CODE`) — neither
  is supplied by the employee. Only account type, opening balance, and status
  come from the create-customer request.
- **Account status values**: `ACTIVE`, `INACTIVE`, `FROZEN`, `CLOSED` — the
  spec didn't enumerate these, so this is a reasonable default set; easy to
  trim or extend in `AccountStatus.java`.
- **Loan bounds**: minimum principal ₹1000, tenure 3–360 months, interest
  rate 0–50% — sanity bounds, not spec'd; adjust in `LoanApplicationRequest`
  / `LoanApprovalRequest` if you want different limits.
- **EMI**: standard reducing-balance formula, calculated once at approval
  (when the interest rate first becomes known) and stored on the loan —
  see `LoanCalculator`.
- **Who can decide a loan**: deliberately no split by loan size or type —
  any Employee or any Manager can approve/reject any loan. `decidedByRole`
  and `decidedByUsername` are still recorded per-loan for an audit trail.

## What I couldn't verify here
This sandbox has no access to Maven Central, so I wasn't able to run
`mvn compile` / `mvn test` against the real dependencies. I did run static
checks (brace/paren balance, package-declaration-vs-folder consistency,
interface-vs-implementation method matching) across all 57 files with no
issues found, but please run a build locally in VS Code before you treat it
as final — if anything doesn't compile, paste me the error and I'll fix it
immediately.
