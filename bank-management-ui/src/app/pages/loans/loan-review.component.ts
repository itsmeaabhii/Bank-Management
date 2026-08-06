import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { LoanService } from '../../core/services/loan.service';
import { Loan, LoanStatus } from '../../core/models/loan.model';
import { CurrencyPipe, DatePipe, NgClass } from '@angular/common';

@Component({
  selector: 'app-loan-review',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe, NgClass],
  templateUrl: './loan-review.component.html',
  styleUrl: './loan-review.component.css'
})
export class LoanReviewComponent implements OnInit {
  private loanSvc = inject(LoanService);
  private fb = inject(FormBuilder);

  loans: Loan[] = [];
  loading = true;
  error = '';
  successMsg = '';

  filterStatus: LoanStatus | '' = '';
  actionLoan: Loan | null = null;
  actionType: 'approve' | 'reject' | null = null;
  actionLoading = false;
  actionError = '';

  approveForm = this.fb.group({
    interestRate: [null as number | null, [Validators.required, Validators.min(0.1), Validators.max(50)]],
    remarks:      ['']
  });

  rejectForm = this.fb.group({
    rejectionReason: ['', Validators.required]
  });

  statuses: Array<LoanStatus | ''> = ['', 'PENDING', 'APPROVED', 'REJECTED', 'DISBURSED'];

  ngOnInit() { this.load(); }

  load() {
    this.loading = true;
    this.loanSvc.getAllLoans(this.filterStatus || undefined).subscribe({
      next: (data) => { this.loans = data; this.loading = false; },
      error: () => { this.error = 'Failed to load loans.'; this.loading = false; }
    });
  }

  setFilter(status: LoanStatus | '') {
    this.filterStatus = status;
    this.load();
  }

  openAction(loan: Loan, type: 'approve' | 'reject') {
    this.actionLoan = loan;
    this.actionType = type;
    this.actionError = '';
    this.approveForm.reset();
    this.rejectForm.reset();
  }

  closeAction() {
    this.actionLoan = null;
    this.actionType = null;
    this.actionError = '';
  }

  confirm() {
    if (!this.actionLoan) return;
    this.actionLoading = true;
    this.actionError = '';

    if (this.actionType === 'approve') {
      if (this.actionLoan.principalAmount > 2000000) {
        this.actionError = 'Cannot approve loan: Amount exceeds maximum allowable limit of ₹20,000,000 (20 Lakhs).';
        this.actionLoading = false;
        return;
      }
      if (this.approveForm.invalid) { this.approveForm.markAllAsTouched(); this.actionLoading = false; return; }
      this.loanSvc.approveLoan(this.actionLoan.id!, this.approveForm.value as any).subscribe({
        next: () => {
          this.successMsg = `Loan #${this.actionLoan!.id} approved!`;
          this.closeAction();
          this.load();
          this.actionLoading = false;
          setTimeout(() => this.successMsg = '', 4000);
        },
        error: (err) => { this.actionError = err?.error?.message ?? 'Approval failed.'; this.actionLoading = false; }
      });
    } else {
      if (this.rejectForm.invalid) { this.rejectForm.markAllAsTouched(); this.actionLoading = false; return; }
      this.loanSvc.rejectLoan(this.actionLoan.id!, this.rejectForm.value as any).subscribe({
        next: () => {
          this.successMsg = `Loan #${this.actionLoan!.id} rejected.`;
          this.closeAction();
          this.load();
          this.actionLoading = false;
          setTimeout(() => this.successMsg = '', 4000);
        },
        error: (err) => { this.actionError = err?.error?.message ?? 'Rejection failed.'; this.actionLoading = false; }
      });
    }
  }

  statusClass(status: string): string {
    switch(status) {
      case 'APPROVED':  return 'badge-success';
      case 'REJECTED':  return 'badge-danger';
      case 'DISBURSED': return 'badge-info';
      default:          return 'badge-warning';
    }
  }
}
