import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { LoanService } from '../../core/services/loan.service';
import { Loan, LoanType } from '../../core/models/loan.model';
import { CurrencyPipe, DatePipe, NgClass } from '@angular/common';
import { CustomValidators } from '../../core/validators/custom-validators';

@Component({
  selector: 'app-my-loans',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe, NgClass],
  templateUrl: './my-loans.component.html',
  styleUrl: './my-loans.component.css'
})
export class MyLoansComponent implements OnInit {
  private loanSvc = inject(LoanService);
  private fb = inject(FormBuilder);

  loans: Loan[] = [];
  loading = true;
  error = '';
  successMsg = '';
  showForm = false;
  applyLoading = false;
  applyError = '';

  loanTypes: LoanType[] = ['HOME', 'PERSONAL', 'EDUCATION', 'VEHICLE', 'BUSINESS'];

  applyForm = this.fb.group({
    loanType:        ['HOME' as LoanType, Validators.required],
    principalAmount: [null as number | null, [Validators.required, Validators.min(1000), CustomValidators.maxLoanAmount(2000000)]],
    tenureMonths:    [null as number | null, [Validators.required, Validators.min(3), Validators.max(360)]],
    purpose:         ['']
  });

  ngOnInit() { this.load(); }

  load() {
    this.loading = true;
    this.loanSvc.getMyLoans().subscribe({
      next: (data) => { this.loans = data; this.loading = false; },
      error: () => { this.error = 'Failed to load loans.'; this.loading = false; }
    });
  }

  toggleForm() {
    this.showForm = !this.showForm;
    this.applyError = '';
    this.applyForm.reset({ loanType: 'HOME' });
  }

  applyForLoan() {
    if (this.applyForm.invalid) { this.applyForm.markAllAsTouched(); return; }
    this.applyLoading = true; this.applyError = '';
    this.loanSvc.applyForLoan(this.applyForm.value as any).subscribe({
      next: () => {
        this.successMsg = 'Loan application submitted successfully!';
        this.showForm = false;
        this.load();
        setTimeout(() => this.successMsg = '', 4000);
        this.applyLoading = false;
      },
      error: (err) => {
        this.applyError = err?.error?.message ?? 'Loan application failed.';
        this.applyLoading = false;
      }
    });
  }

  statusClass(status: string): string {
    switch(status) {
      case 'APPROVED':   return 'badge-success';
      case 'REJECTED':   return 'badge-danger';
      case 'DISBURSED':  return 'badge-info';
      default:           return 'badge-warning';
    }
  }
}
