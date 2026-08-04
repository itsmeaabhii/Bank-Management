export type TransactionType = 'DEPOSIT' | 'WITHDRAWAL' | 'TRANSFER_IN' | 'TRANSFER_OUT' | 'LOAN_DISBURSEMENT' | 'LOAN_REPAYMENT';

export interface Transaction {
  id?: number;
  transactionType: TransactionType;
  amount: number;
  balanceAfter: number;
  description: string;
  relatedAccountNumber?: string;
  transactionDate: string;
}

/** POST /api/account/deposit */
export interface DepositRequest { amount: number; description?: string; }

/** POST /api/account/withdraw */
export interface WithdrawRequest { amount: number; description?: string; }

/** POST /api/account/transfer */
export interface TransferRequest {
  targetAccountNumber: string;
  amount: number;
  description?: string;
}

