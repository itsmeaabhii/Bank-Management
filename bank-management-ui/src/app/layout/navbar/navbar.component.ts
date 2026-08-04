import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent {
  auth = inject(AuthService);
  router = inject(Router);
  today = new Date();

  getPageTitle(): string {
    const url = this.router.url;
    if (url.includes('/dashboard'))    return 'Dashboard';
    if (url.includes('/customers'))    return 'Customer Management';
    if (url.includes('/employees'))    return 'Employee Management';
    if (url.includes('/transactions')) return 'Transaction History';
    if (url.includes('/account'))      return 'My Account';
    if (url.includes('/my-loans'))     return 'My Loans';
    if (url.includes('/loans'))        return 'Loan Review';
    return 'Portal';
  }
}
