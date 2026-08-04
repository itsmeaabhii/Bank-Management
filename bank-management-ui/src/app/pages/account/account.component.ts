import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { AccountService, BalanceResponse } from '../../core/services/account.service';
import { Transaction } from '../../core/models/transaction.model';
import { TransactionService } from '../../core/services/transaction.service';
import { CurrencyPipe, DatePipe, NgClass } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-account',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe, NgClass, RouterLink],
  templateUrl: './account.component.html',
  styleUrl: './account.component.css'
})
export class AccountComponent implements OnInit {
  private accountSvc = inject(AccountService);
  private txnSvc    = inject(TransactionService);
  private fb        = inject(FormBuilder);

  balance?: BalanceResponse;
  recentTxns: Transaction[] = [];
  loadingBalance = true;
  loadingTxns    = true;
  balanceError   = '';
  txnError       = '';

  activeOp: 'deposit' | 'withdraw' | 'transfer' | null = null;
  opLoading   = false;
  opSuccess   = '';
  opError     = '';

  depositForm = this.fb.group({
    amount:      [null as number | null, [Validators.required, Validators.min(1)]],
    description: ['']
  });

  withdrawForm = this.fb.group({
    amount:      [null as number | null, [Validators.required, Validators.min(1)]],
    description: ['']
  });

  transferForm = this.fb.group({
    targetAccountNumber: ['', Validators.required],
    amount:              [null as number | null, [Validators.required, Validators.min(1)]],
    description:         ['']
  });

  ngOnInit() {
    this.loadBalance();
    this.loadTransactions();
  }

  loadBalance() {
    this.loadingBalance = true;
    this.accountSvc.getBalance().subscribe({
      next: (b) => { this.balance = b; this.loadingBalance = false; },
      error: () => { this.balanceError = 'Failed to load balance.'; this.loadingBalance = false; }
    });
  }

  loadTransactions() {
    this.loadingTxns = true;
    this.txnSvc.getMyTransactions().subscribe({
      next: (data) => { this.recentTxns = data.slice(0, 5); this.loadingTxns = false; },
      error: () => { this.txnError = 'Failed to load transactions.'; this.loadingTxns = false; }
    });
  }

  setOp(op: 'deposit' | 'withdraw' | 'transfer' | null) {
    this.activeOp = op;
    this.opSuccess = '';
    this.opError   = '';
    this.depositForm.reset();
    this.withdrawForm.reset();
    this.transferForm.reset();
  }

  doDeposit() {
    if (this.depositForm.invalid) { this.depositForm.markAllAsTouched(); return; }
    this.opLoading = true; this.opError = '';
    this.accountSvc.deposit(this.depositForm.value as any).subscribe({
      next: () => {
        this.opSuccess = 'Deposit successful!';
        this.opLoading = false;
        this.loadBalance();
        this.loadTransactions();
        this.depositForm.reset();
      },
      error: (err) => { this.opError = err?.error?.message ?? 'Deposit failed.'; this.opLoading = false; }
    });
  }

  doWithdraw() {
    if (this.withdrawForm.invalid) { this.withdrawForm.markAllAsTouched(); return; }
    this.opLoading = true; this.opError = '';
    this.accountSvc.withdraw(this.withdrawForm.value as any).subscribe({
      next: () => {
        this.opSuccess = 'Withdrawal successful!';
        this.opLoading = false;
        this.loadBalance();
        this.loadTransactions();
        this.withdrawForm.reset();
      },
      error: (err) => { this.opError = err?.error?.message ?? 'Withdrawal failed.'; this.opLoading = false; }
    });
  }

  doTransfer() {
    if (this.transferForm.invalid) { this.transferForm.markAllAsTouched(); return; }
    this.opLoading = true; this.opError = '';
    this.accountSvc.transfer(this.transferForm.value as any).subscribe({
      next: () => {
        this.opSuccess = 'Transfer successful!';
        this.opLoading = false;
        this.loadBalance();
        this.loadTransactions();
        this.transferForm.reset();
      },
      error: (err) => { this.opError = err?.error?.message ?? 'Transfer failed.'; this.opLoading = false; }
    });
  }

  typeClass(type: string): string {
    switch(type) {
      case 'DEPOSIT':          return 'badge-success';
      case 'WITHDRAWAL':       return 'badge-danger';
      case 'TRANSFER_IN':      return 'badge-success';
      case 'TRANSFER_OUT':     return 'badge-danger';
      case 'LOAN_DISBURSEMENT': return 'badge-info';
      case 'LOAN_REPAYMENT':   return 'badge-warning';
      default:                 return 'badge-info';
    }
  }
}
