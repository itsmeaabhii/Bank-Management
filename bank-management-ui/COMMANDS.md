# Commands — National Bank Management UI

All commands are run from inside the project folder:

```
cd "/Users/abhishek/Desktop/bankManagment /bank-management-ui"
```

> **Note:** Node.js is installed at `/usr/local/bin/` on this machine.
> Always prefix commands with `PATH="/usr/local/bin:$PATH"` if your terminal
> can't find `npm` or `ng` by default.

---

## 1. Install Dependencies

Run this **once** after cloning or downloading the project to install all required packages.

```bash
PATH="/usr/local/bin:$PATH" npm install
```

This installs everything listed in `package.json` into the `node_modules/` folder.  
Do NOT commit `node_modules/` to Git — it's already in `.gitignore`.

---

## 2. Start Development Server

Starts the app locally on `http://localhost:4200` with **live reload**.  
Any file you save is instantly reflected in the browser — no restart needed.

```bash
PATH="/usr/local/bin:$PATH" npm start
```

Or equivalently:

```bash
PATH="/usr/local/bin:$PATH" npx ng serve
```

- App runs at: **http://localhost:4200**
- The backend (Spring Boot) must be running at **http://localhost:8080** for API calls to work.
- Press `Ctrl + C` in the terminal to stop the server.

---

## 3. Build for Production

Compiles and bundles the app into optimized static files.  
Output is placed in the `dist/bank-management-ui/` folder.

```bash
PATH="/usr/local/bin:$PATH" npm run build
```

The `dist/` folder can then be deployed to any web server (Apache, Nginx, etc.)  
or provided to the backend team to serve as static files from Spring Boot.

---

## 4. Build and Watch (Dev Build)

Runs a build that automatically rebuilds whenever a file changes.  
Useful when you want to test the built output locally without the dev server.

```bash
PATH="/usr/local/bin:$PATH" npx ng build --watch
```

---

## 5. Check Angular Version

Verify the installed Angular CLI and package versions.

```bash
PATH="/usr/local/bin:$PATH" npx ng version
```

Expected output includes:
```
Angular CLI: 19.2.x
Angular:     19.2.25
```

---

## 6. Check Node & npm Version

```bash
/usr/local/bin/node --version
# v24.x.x

PATH="/usr/local/bin:$PATH" npm --version
# 11.x.x
```

---

## 7. Add a New Angular Component (if needed)

To generate a new standalone component inside the pages folder:

```bash
PATH="/usr/local/bin:$PATH" npx ng generate component pages/my-new-page --standalone --skip-tests
```

To generate a new service:

```bash
PATH="/usr/local/bin:$PATH" npx ng generate service core/services/my-new-service --skip-tests
```

---

## Full Startup Sequence (First Time)

Run these commands in order when setting up the project for the first time:

```bash
# Step 1 — Enter the project folder
cd "/Users/abhishek/Desktop/bankManagment /bank-management-ui"

# Step 2 — Install all packages
PATH="/usr/local/bin:$PATH" npm install

# Step 3 — Start the development server
PATH="/usr/local/bin:$PATH" npm start

# Step 4 — Open your browser
# → http://localhost:4200
```

Make sure the **Spring Boot backend** is also running on port `8080` before using the app.

---

## Quick Reference

| Task                    | Command                                              |
|-------------------------|------------------------------------------------------|
| Install packages        | `npm install`                                        |
| Run dev server          | `npm start`                                          |
| Build for production    | `npm run build`                                      |
| Check Angular version   | `npx ng version`                                     |
| Generate component      | `npx ng generate component pages/name --standalone` |
| Generate service        | `npx ng generate service core/services/name`        |
