import { Component, inject, OnInit } from '@angular/core';
import { TransactionService } from '../../core/services/transaction.service';
import { Transaction } from '../../core/models/transaction.model';
import { DatePipe, CurrencyPipe, NgClass, TitleCasePipe } from '@angular/common';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [DatePipe, CurrencyPipe, NgClass, TitleCasePipe],
  templateUrl: './transactions.component.html',
  styleUrl: './transactions.component.css'
})
export class TransactionsComponent implements OnInit {
  txnSvc = inject(TransactionService);

  transactions: Transaction[] = [];
  filtered: Transaction[] = [];
  loading = true;
  error = '';
  searchTerm = '';
  filterType = '';

  ngOnInit() { this.load(); }

  load() {
    this.loading = true;
    this.txnSvc.getMyTransactions().subscribe({
      next: (data) => {
        this.transactions = data;
        this.applyFilters();
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load transactions. Please check backend connection.';
        this.loading = false;
      }
    });
  }

  applyFilters() {
    let result = [...this.transactions];
    const t = this.searchTerm.toLowerCase();
    if (t) {
      result = result.filter(tx =>
        tx.description?.toLowerCase().includes(t) ||
        (tx.relatedAccountNumber ?? '').toLowerCase().includes(t) ||
        tx.transactionType.toLowerCase().includes(t)
      );
    }
    if (this.filterType) result = result.filter(tx => tx.transactionType === this.filterType);
    this.filtered = result;
  }

  search(term: string)  { this.searchTerm = term;  this.applyFilters(); }
  setType(type: string) { this.filterType = type;  this.applyFilters(); }

  get totalAmount()  { return this.filtered.reduce((s, t) => s + t.amount, 0); }
  get latestBalance(){ return this.filtered.length > 0 ? this.filtered[0].balanceAfter : 0; }

  typeClass(type: string): string {
    switch(type) {
      case 'DEPOSIT':         return 'badge-success';
      case 'WITHDRAWAL':      return 'badge-danger';
      case 'TRANSFER_IN':     return 'badge-success';
      case 'TRANSFER_OUT':    return 'badge-danger';
      case 'LOAN_DISBURSEMENT': return 'badge-info';
      case 'LOAN_REPAYMENT':  return 'badge-warning';
      default:                return 'badge-info';
    }
  }
}
