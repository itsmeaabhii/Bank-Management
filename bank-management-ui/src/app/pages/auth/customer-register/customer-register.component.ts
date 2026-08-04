import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * Customer self-registration is not supported in this system.
 * Customers are registered by Bank Employees via the Customer Management panel.
 */
@Component({
  selector: 'app-customer-register',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="auth-page">
      <div class="auth-form-section" style="width:100%; display:flex; justify-content:center; align-items:center; min-height:100vh;">
        <div class="auth-card" style="max-width:500px; text-align:center;">
          <div class="auth-header">
            <h1 class="auth-title">Customer Registration</h1>
            <p class="auth-subtitle">Self-registration is not available online.</p>
          </div>
          <div class="alert alert-info">
            To open a bank account, please visit your nearest branch.<br>
            A bank employee will register you in the system.
          </div>
          <a routerLink="/customer/login" class="btn btn-primary" style="margin-top:16px;">Go to Customer Login</a>
        </div>
      </div>
    </div>
  `
})
export class CustomerRegisterComponent {}
