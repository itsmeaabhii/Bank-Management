import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Transaction, DepositRequest, WithdrawRequest, TransferRequest } from '../models/transaction.model';
import { ApiResponse } from '../models/api-response.model';

export interface BalanceResponse {
  accountNumber: string;
  balance: number;
}

@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly BASE = '/api/account';
  private http = inject(HttpClient);

  /** GET /api/account/balance */
  getBalance(): Observable<BalanceResponse> {
    return this.http.get<ApiResponse<BalanceResponse>>(`${this.BASE}/balance`).pipe(map(r => r.data));
  }

  /** POST /api/account/deposit */
  deposit(req: DepositRequest): Observable<Transaction> {
    return this.http.post<ApiResponse<Transaction>>(`${this.BASE}/deposit`, req).pipe(map(r => r.data));
  }

  /** POST /api/account/withdraw */
  withdraw(req: WithdrawRequest): Observable<Transaction> {
    return this.http.post<ApiResponse<Transaction>>(`${this.BASE}/withdraw`, req).pipe(map(r => r.data));
  }

  /** POST /api/account/transfer */
  transfer(req: TransferRequest): Observable<Transaction> {
    const payload = {
      destinationAccountNumber: req.targetAccountNumber,
      amount: req.amount,
      description: req.description
    };
    return this.http.post<ApiResponse<Transaction>>(`${this.BASE}/transfer`, payload).pipe(map(r => r.data));
  }
}
