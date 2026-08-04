import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Transaction } from '../models/transaction.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly API = '/api/account/transactions';
  private http = inject(HttpClient);

  /** GET /api/account/transactions — customer's own transaction history */
  getMyTransactions(): Observable<Transaction[]> {
    return this.http.get<ApiResponse<Transaction[]>>(this.API).pipe(map(r => r.data));
  }
}
