import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'auth/login', pathMatch: 'full' },

  // ── Auth routes (public) ────────────────────────────────────────────────────
  {
    path: 'auth/login',
    loadComponent: () => import('./pages/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'customer/login',
    loadComponent: () => import('./pages/auth/customer-login/customer-login.component').then(m => m.CustomerLoginComponent)
  },
  {
    path: 'manager/login',
    loadComponent: () => import('./pages/auth/manager-login/manager-login.component').then(m => m.ManagerLoginComponent)
  },

  // ── Shared protected routes (any logged-in role) ────────────────────────────
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },

  // ── Employee routes (EMPLOYEE and MANAGER can access customers) ─────────────
  {
    path: 'customers',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/customers/customer-list/customer-list.component').then(m => m.CustomerListComponent)
  },
  {
    path: 'customers/add',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/customers/customer-form/customer-form.component').then(m => m.CustomerFormComponent)
  },
  {
    path: 'customers/edit/:id',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/customers/customer-form/customer-form.component').then(m => m.CustomerFormComponent)
  },

  // ── Manager routes (MANAGER only) ─────────────────────────────────────────
  {
    path: 'employees',
    canActivate: [authGuard, roleGuard('manager')],
    loadComponent: () => import('./pages/employees/employee-list/employee-list.component').then(m => m.EmployeeListComponent)
  },
  {
    path: 'employees/add',
    canActivate: [authGuard, roleGuard('manager')],
    loadComponent: () => import('./pages/employees/employee-form/employee-form.component').then(m => m.EmployeeFormComponent)
  },
  {
    path: 'employees/edit/:id',
    canActivate: [authGuard, roleGuard('manager')],
    loadComponent: () => import('./pages/employees/employee-form/employee-form.component').then(m => m.EmployeeFormComponent)
  },

  // ── Loan routes (employee & manager: review; customer: my loans) ───────────
  {
    path: 'loans',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/loans/loan-review.component').then(m => m.LoanReviewComponent)
  },

  // ── Customer-only routes ───────────────────────────────────────────────────
  {
    path: 'account',
    canActivate: [authGuard, roleGuard('customer')],
    loadComponent: () => import('./pages/account/account.component').then(m => m.AccountComponent)
  },
  {
    path: 'transactions',
    canActivate: [authGuard, roleGuard('customer')],
    loadComponent: () => import('./pages/transactions/transactions.component').then(m => m.TransactionsComponent)
  },
  {
    path: 'my-loans',
    canActivate: [authGuard, roleGuard('customer')],
    loadComponent: () => import('./pages/loans/my-loans.component').then(m => m.MyLoansComponent)
  },

  // ── Fallback ───────────────────────────────────────────────────────────────
  { path: '**', redirectTo: 'auth/login' }
];
