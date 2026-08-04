# National Bank — Management Portal (Frontend)

Enterprise Bank Management Web Application built with **Angular 19** (Standalone Components), connected to a **Spring Boot 4 / Java 21** REST backend.

---

## Quick Start

### Prerequisites
- Node.js 18+ & npm
- Backend running on `http://localhost:8080`

### Installation & Execution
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
- 💰 **Banking Operations**: Real-time Deposit, Withdrawal, and Fund Transfers with automatic balance recalculation.
- 🏦 **Account & Customer Management**: Full customer onboarding (SSN, Aadhar, PAN, Account Type & Initial Deposit).
- 👥 **Employee Management (Manager Only)**: Manager portal for creating, updating, and revoking employee credentials.
- 🏛️ **Loan Lifecycle**: Customer loan applications with real-time EMI calculation and Manager/Employee approval workflows.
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
