# Angular UI CLI & Terminal Commands Reference

This document provides a comprehensive command reference for building, running, testing, and troubleshooting the **National Bank Management UI**.

---

## 1. Running the Application

### Development Server (with Backend Proxy)
```bash
npm start
```
*Equivalent to `ng serve --proxy-config proxy.conf.json`.*
- Starts the development server at **`http://localhost:4200`**.
- Proxies all `/api/*` requests to the Spring Boot backend (`http://localhost:8080`).

### Development Server on a Custom Port
```bash
npx ng serve --port 4300 --proxy-config proxy.conf.json
```

---

## 2. Building for Production

### Development Mode Build (Fast, un-minified)
```bash
npx ng build --configuration development
```

### Production Build (Optimized, minified)
```bash
npm run build
```
- Output directory: `dist/bank-management-ui/`

---

## 3. Dependency Management

### Install Node Dependencies
```bash
npm install
```

### Audit & Security Fixes
```bash
npm audit
npm audit fix
```

---

## 4. Code Generation (Angular Schematics)

### Generate a Component
```bash
npx ng g c pages/my-feature
```

### Generate a Service
```bash
npx ng g s core/services/my-service
```

### Generate a Guard
```bash
npx ng g guard core/guards/my-guard
```

---

## 5. Port Management & Troubleshooting

### Check If Port 4200 (UI) is Running
```bash
lsof -i:4200
```

### Check If Port 8080 (Backend) is Running
```bash
lsof -i:8080
```

### Kill Process on Port 4200
```bash
kill -9 $(lsof -t -i:4200)
```

### Kill Process on Port 8080
```bash
kill -9 $(lsof -t -i:8080)
```

### Kill All Active Project Ports at Once
```bash
kill -9 $(lsof -t -i:8080 -i:4200) 2>/dev/null || true
```

---

## 6. E2E Integration Test Execution

### Run Full System Integration Test Script
```bash
node "../.gemini/antigravity-ide/brain/c45cec8e-c042-43ce-bf14-09624c79a79a/scratch/test_flow.js"
```
*Executes all 11 end-to-end user workflows against the Spring Boot backend.*
