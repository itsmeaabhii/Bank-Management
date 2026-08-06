# National Bank — Management Portal (Frontend)

Enterprise Bank Management Web Application built with **Angular 19** (Standalone Components), connected to a **Spring Boot 4 / Java 21** REST backend.

---

## Quick Start

### Prerequisites
- Node.js 18+ & npm
- Backend running on `http://localhost:8080`

### Installation & Execution

#### Running Backend (Spring Boot with Embedded JDK/Maven)
```bash
cd bank-management-system
JAVA_HOME="$(pwd)/jdk-temp/jdk-21.0.2+13/Contents/Home" ./jdk-temp/apache-maven-3.9.6/bin/mvn spring-boot:run
```

#### Running Frontend (Angular UI)
```bash
# 1. Navigate to UI directory
cd bank-management-ui

# 2. Install dependencies
npm install

# 3. Start development server with proxy
npm start
```
> Open your browser at **`http://localhost:4200`**. All `/api/*` requests will be proxied automatically to `http://localhost:8080`.

---

## Key Features

- 🔐 **Multi-Role Authentication**: Role-based access for `CUSTOMER`, `EMPLOYEE`, and `MANAGER`.
- 🔒 **Payment Password Confirmation Modal**: High-security password popup modal on Deposit, Withdraw, and Transfer operations that verifies active credentials before executing funds transfer.
- 💰 **Banking Operations**: Real-time Deposit, Withdrawal, and Fund Transfers with automatic balance recalculation.
- 📱 **Mobile Responsive Design**: Top horizontal scrollable navigation bar and clean responsive card/table grid layouts across all mobile, tablet, and desktop viewports.
- 📝 **Strict & User-Friendly Form Validations**:
  - **First & Last Name**: Alphabetic validation (strictly no numbers allowed).
  - **Aadhaar Number**: 12 numeric digits validation.
  - **Date of Birth**: Past date validation (future dates strictly blocked).
  - **Phone Number**: 10 numeric digits validation.
  - **PAN Number**: Standard format (`ABCDE1234F`).
  - **Password**: Min 10 chars with uppercase, lowercase, digit, and special character.
- 🏛️ **Loan Lifecycle & ₹20 Lakh Cap**: Loan application and review desk with EMI calculations and a **₹20,000,000 (20 Lakhs)** maximum principal cap.
- 👥 **Employee Management (Manager Only)**: Manager portal for creating, updating, and revoking employee credentials.
- 📋 **Transaction Ledger**: Filterable, searchable transaction history audit log with status tags.
- 🛡️ **JWT Security**: Automatic Bearer token attachment via HTTP Interceptor with local session management.

---

## Documentation Links

- 📖 **[Detailed UI Architecture & File Explanation](./UI_ARCHITECTURE_EXPLANATION.md)** — Comprehensive breakdown of every file, component flow, and system architecture.
- ⚙️ **[CLI Commands Reference](./COMMANDS.md)** — Command-line reference for development, testing, and production builds.

---

## Port & Proxy Configuration

The Angular application runs on `http://localhost:4200` by default. It uses `proxy.conf.json` to route `/api` calls directly to the Spring Boot server on port `8080`:

```json
{
  "/api": {
    "target": "http://localhost:8080",
    "secure": false,
    "changeOrigin": true
  }
}
```

---

## Default Test Credentials

| Role | Username / Email | Password | Allowed Access |
| :--- | :--- | :--- | :--- |
| **Manager** | `manager123` | `Manager@12345` | Employee Management, Loan Reviews, Customers Overview |
| **Employee** | `admin1234` | `Admin@12345` | Customer Onboarding & Editing, Loan Reviews |
| **Customer** | *(created by employee)* | *(set on registration)* | Account Balance, Deposit, Withdraw, Transfer, My Loans |

