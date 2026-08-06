import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { AccountService, BalanceResponse } from '../../core/services/account.service';
import { Transaction } from '../../core/models/transaction.model';
import { TransactionService } from '../../core/services/transaction.service';
import { CurrencyPipe, DatePipe, NgClass, TitleCasePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-account',
  standalone: true,
  imports: [ReactiveFormsModule, FormsModule, CurrencyPipe, DatePipe, NgClass, TitleCasePipe, RouterLink],
  templateUrl: './account.component.html',
  styleUrl: './account.component.css'
})
export class AccountComponent implements OnInit {
  private accountSvc = inject(AccountService);
  private txnSvc    = inject(TransactionService);
  private authSvc   = inject(AuthService);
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

  // Password confirmation modal state
  showPasswordModal = false;
  confirmPassword = '';
  passwordError = '';
  pendingOp: 'deposit' | 'withdraw' | 'transfer' | null = null;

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
    this.closePasswordModal();
    this.depositForm.reset();
    this.withdrawForm.reset();
    this.transferForm.reset();
  }

  requestConfirmation(op: 'deposit' | 'withdraw' | 'transfer') {
    if (op === 'deposit' && this.depositForm.invalid) { this.depositForm.markAllAsTouched(); return; }
    if (op === 'withdraw' && this.withdrawForm.invalid) { this.withdrawForm.markAllAsTouched(); return; }
    if (op === 'transfer' && this.transferForm.invalid) { this.transferForm.markAllAsTouched(); return; }

    this.pendingOp = op;
    this.confirmPassword = '';
    this.passwordError = '';
    this.showPasswordModal = true;
  }

  closePasswordModal() {
    this.showPasswordModal = false;
    this.pendingOp = null;
    this.confirmPassword = '';
    this.passwordError = '';
  }

  get pendingAmount(): number | null {
    if (this.pendingOp === 'deposit') return this.depositForm.value.amount ?? null;
    if (this.pendingOp === 'withdraw') return this.withdrawForm.value.amount ?? null;
    if (this.pendingOp === 'transfer') return this.transferForm.value.amount ?? null;
    return null;
  }

  confirmAndExecute() {
    if (!this.confirmPassword || this.confirmPassword.trim().length === 0) {
      this.passwordError = 'Password is required to confirm payment transaction.';
      return;
    }

    this.opLoading = true;
    this.passwordError = '';

    this.authSvc.verifyPassword(this.confirmPassword).subscribe(isValid => {
      if (!isValid) {
        this.passwordError = 'Incorrect password! Payment authorization failed.';
        this.opLoading = false;
        return;
      }

      if (this.pendingOp === 'deposit') this.doDeposit();
      else if (this.pendingOp === 'withdraw') this.doWithdraw();
      else if (this.pendingOp === 'transfer') this.doTransfer();
    });
  }

  private doDeposit() {
    this.opLoading = true; this.opError = '';
    this.accountSvc.deposit(this.depositForm.value as any).subscribe({
      next: () => {
        this.opSuccess = 'Deposit successful!';
        this.opLoading = false;
        this.closePasswordModal();
        this.loadBalance();
        this.loadTransactions();
        this.depositForm.reset();
      },
      error: (err) => {
        this.opError = err?.error?.message ?? 'Deposit failed.';
        this.opLoading = false;
        this.closePasswordModal();
      }
    });
  }

  private doWithdraw() {
    this.opLoading = true; this.opError = '';
    this.accountSvc.withdraw(this.withdrawForm.value as any).subscribe({
      next: () => {
        this.opSuccess = 'Withdrawal successful!';
        this.opLoading = false;
        this.closePasswordModal();
        this.loadBalance();
        this.loadTransactions();
        this.withdrawForm.reset();
      },
      error: (err) => {
        this.opError = err?.error?.message ?? 'Withdrawal failed.';
        this.opLoading = false;
        this.closePasswordModal();
      }
    });
  }

  private doTransfer() {
    this.opLoading = true; this.opError = '';
    this.accountSvc.transfer(this.transferForm.value as any).subscribe({
      next: () => {
        this.opSuccess = 'Transfer successful!';
        this.opLoading = false;
        this.closePasswordModal();
        this.loadBalance();
        this.loadTransactions();
        this.transferForm.reset();
      },
      error: (err) => {
        this.opError = err?.error?.message ?? 'Transfer failed.';
        this.opLoading = false;
        this.closePasswordModal();
      }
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
