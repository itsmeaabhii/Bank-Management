import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CustomerService } from '../../core/services/customer.service';
import { EmployeeService } from '../../core/services/employee.service';
import { TransactionService } from '../../core/services/transaction.service';
import { AccountService } from '../../core/services/account.service';
import { AuthService } from '../../core/services/auth.service';
import { DatePipe, CurrencyPipe } from '@angular/common';
import { Transaction } from '../../core/models/transaction.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, DatePipe, CurrencyPipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  auth = inject(AuthService);
  customerSvc = inject(CustomerService);
  employeeSvc = inject(EmployeeService);
  txnSvc      = inject(TransactionService);
  accountSvc  = inject(AccountService);

  customerCount  = 0;
  employeeCount  = 0;
  recentTxns: Transaction[] = [];
  totalTxnAmount = 0;
  balance?: number;
  accountNumber?: string;
  loading = true;

  get role()     { return this.auth.getRole(); }
  get username() { return this.auth.getUsername(); }

  ngOnInit() {
    const role = this.role;

    if (role === 'employee' || role === 'manager') {
      // Employee/manager: load customers + employees counts
      if (role === 'employee' || role === 'manager') {
        this.customerSvc.getAll().subscribe({
          next: (data) => this.customerCount = data.length,
          error: () => this.customerCount = 0
        });
      }
      if (role === 'manager') {
        this.employeeSvc.getAll().subscribe({
          next: (data) => this.employeeCount = data.length,
          error: () => this.employeeCount = 0
        });
      }
      this.loading = false;
    }

    if (role === 'customer') {
      // Customer: load balance + recent transactions
      this.accountSvc.getBalance().subscribe({
        next: (b) => { this.balance = b.balance; this.accountNumber = b.accountNumber; },
        error: () => {}
      });
      this.txnSvc.getMyTransactions().subscribe({
        next: (data) => {
          this.recentTxns = data.slice(0, 5);
          this.totalTxnAmount = data.reduce((sum, t) => sum + t.amount, 0);
          this.loading = false;
        },
        error: () => { this.loading = false; }
      });
    }
  }
}
