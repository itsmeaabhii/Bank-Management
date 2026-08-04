export type LoanType = 'HOME' | 'PERSONAL' | 'EDUCATION' | 'VEHICLE' | 'BUSINESS';
export type LoanStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'DISBURSED';

export interface Loan {
  id?: number;
  customerId: number;
  customerName: string;
  loanType: LoanType;
  principalAmount: number;
  tenureMonths: number;
  interestRate: number;
  emiAmount: number;
  status: LoanStatus;
  purpose?: string;
  rejectionReason?: string;
  decidedByRole?: string;
  decidedByUsername?: string;
  appliedDate?: string;
  decisionDate?: string;
}

/** POST /api/customer/loans/apply */
export interface LoanApplicationRequest {
  loanType: LoanType;
  principalAmount: number;
  tenureMonths: number;
  purpose?: string;
}

/** PUT /api/loans/{id}/approve */
export interface LoanApprovalRequest {
  interestRate: number;
  remarks?: string;
}

/** PUT /api/loans/{id}/reject */
export interface LoanRejectionRequest {
  rejectionReason: string;
}
