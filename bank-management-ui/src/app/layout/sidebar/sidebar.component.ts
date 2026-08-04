import { Component, inject } from '@angular/core';
import { TitleCasePipe } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, TitleCasePipe],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css'
})
export class SidebarComponent {
  auth = inject(AuthService);
  router = inject(Router);

  get role() { return this.auth.getRole(); }

  get menuItems() {
    const role = this.role;
    if (role === 'customer') {
      return [
        { label: 'Dashboard',     icon: '⊞', route: '/dashboard' },
        { label: 'My Account',    icon: '💰', route: '/account' },
        { label: 'Transactions',  icon: '₹',  route: '/transactions' },
        { label: 'My Loans',      icon: '🏛️', route: '/my-loans' },
      ];
    }
    if (role === 'manager') {
      return [
        { label: 'Dashboard',  icon: '⊞',  route: '/dashboard' },
        { label: 'Customers',  icon: '👤', route: '/customers' },
        { label: 'Employees',  icon: '🏷️', route: '/employees' },
        { label: 'Loan Review',icon: '🏛️', route: '/loans' },
      ];
    }
    // employee
    return [
      { label: 'Dashboard',  icon: '⊞',  route: '/dashboard' },
      { label: 'Customers',  icon: '👤', route: '/customers' },
      { label: 'Loan Review',icon: '🏛️', route: '/loans' },
    ];
  }

  logout() { this.auth.logout(); }
}
