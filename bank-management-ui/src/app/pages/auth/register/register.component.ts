import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * Employee self-registration is not supported in this system.
 * Employees are created by the Manager via the Employee Management panel.
 */
@Component({
  selector: 'app-register',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="auth-page">
      <div class="auth-form-section" style="width:100%; display:flex; justify-content:center; align-items:center; min-height:100vh;">
        <div class="auth-card" style="max-width:500px; text-align:center;">
          <div class="auth-header">
            <h1 class="auth-title">Employee Registration</h1>
            <p class="auth-subtitle">Self-registration is not available.</p>
          </div>
          <div class="alert alert-info">
            Employee accounts are created by the <strong>Branch Manager</strong>.<br>
            Contact your manager to get your login credentials.
          </div>
          <a routerLink="/auth/login" class="btn btn-primary" style="margin-top:16px;">Go to Employee Login</a>
        </div>
      </div>
    </div>
  `
})
export class RegisterComponent {}
