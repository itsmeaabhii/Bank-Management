import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import {
  Loan, LoanApplicationRequest, LoanApprovalRequest, LoanRejectionRequest, LoanStatus
} from '../models/loan.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class LoanService {
  private readonly BASE = '/api';
  private http = inject(HttpClient);

  // ── CUSTOMER endpoints ──────────────────────────────────────────────────────

  /** POST /api/customer/loans/apply */
  applyForLoan(req: LoanApplicationRequest): Observable<Loan> {
    return this.http
      .post<ApiResponse<Loan>>(`${this.BASE}/customer/loans/apply`, req)
      .pipe(map(r => r.data));
  }

  /** GET /api/customer/loans */
  getMyLoans(): Observable<Loan[]> {
    return this.http
      .get<ApiResponse<Loan[]>>(`${this.BASE}/customer/loans`)
      .pipe(map(r => r.data));
  }

  // ── EMPLOYEE / MANAGER endpoints ────────────────────────────────────────────

  /** GET /api/loans?status=PENDING */
  getAllLoans(status?: LoanStatus): Observable<Loan[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    return this.http
      .get<ApiResponse<Loan[]>>(`${this.BASE}/loans`, { params })
      .pipe(map(r => r.data));
  }

  /** GET /api/loans/{id} */
  getLoanById(id: number): Observable<Loan> {
    return this.http
      .get<ApiResponse<Loan>>(`${this.BASE}/loans/${id}`)
      .pipe(map(r => r.data));
  }

  /** PUT /api/loans/{id}/approve */
  approveLoan(id: number, req: LoanApprovalRequest): Observable<Loan> {
    return this.http
      .put<ApiResponse<Loan>>(`${this.BASE}/loans/${id}/approve`, req)
      .pipe(map(r => r.data));
  }

  /** PUT /api/loans/{id}/reject */
  rejectLoan(id: number, req: LoanRejectionRequest): Observable<Loan> {
    return this.http
      .put<ApiResponse<Loan>>(`${this.BASE}/loans/${id}/reject`, req)
      .pipe(map(r => r.data));
  }
}
