import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CustomerService } from '../../../core/services/customer.service';
import { Customer } from '../../../core/models/customer.model';
import { DecimalPipe } from '@angular/common';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [RouterLink, DecimalPipe],
  templateUrl: './customer-list.component.html',
  styleUrl: './customer-list.component.css'
})
export class CustomerListComponent implements OnInit {
  customerSvc = inject(CustomerService);

  customers: Customer[] = [];
  filtered: Customer[] = [];
  loading = true;
  error = '';
  successMsg = '';
  searchTerm = '';

  ngOnInit() { this.load(); }

  load() {
    this.loading = true;
    this.customerSvc.getAll().subscribe({
      next: (data) => {
        this.customers = data;
        this.filtered = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load customers. Please check backend connection.';
        this.loading = false;
      }
    });
  }

  search(term: string) {
    this.searchTerm = term;
    const t = term.toLowerCase();
    this.filtered = this.customers.filter(c =>
      c.firstName.toLowerCase().includes(t) ||
      c.lastName.toLowerCase().includes(t) ||
      c.email.toLowerCase().includes(t) ||
      c.ssnId.toLowerCase().includes(t) ||
      (c.account?.accountNumber ?? '').toLowerCase().includes(t)
    );
  }

  delete(id: number) {
    if (!confirm('Are you sure you want to delete this customer?')) return;
    this.customerSvc.delete(id).subscribe({
      next: () => {
        this.successMsg = 'Customer deleted successfully.';
        this.load();
        setTimeout(() => this.successMsg = '', 3000);
      },
      error: () => this.error = 'Failed to delete customer.'
    });
  }
}
