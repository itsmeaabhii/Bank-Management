import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, map, of, catchError } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';

export interface EmployeeLoginRequest {
  username: string;
  password: string;
}

export interface CustomerLoginRequest {
  email: string;
  password: string;
}

export interface ManagerLoginRequest {
  username: string;
  password: string;
}

export interface LoginData {
  token: string;
  tokenType: string;
  role: string;
  userId: number;
  username: string;
  expiresInMs: number;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly BASE = '/api';
  private http = inject(HttpClient);
  private router = inject(Router);

  employeeLogin(req: EmployeeLoginRequest): Observable<LoginData> {
    return this.http
      .post<ApiResponse<LoginData>>(`${this.BASE}/employee/login`, req)
      .pipe(map(res => { this.saveSession(res.data, 'employee'); return res.data; }));
  }

  customerLogin(req: CustomerLoginRequest): Observable<LoginData> {
    return this.http
      .post<ApiResponse<LoginData>>(`${this.BASE}/customer/login`, req)
      .pipe(map(res => { this.saveSession(res.data, 'customer'); return res.data; }));
  }

  managerLogin(req: ManagerLoginRequest): Observable<LoginData> {
    return this.http
      .post<ApiResponse<LoginData>>(`${this.BASE}/manager/login`, req)
      .pipe(map(res => { this.saveSession(res.data, 'manager'); return res.data; }));
  }

  verifyPassword(password: string): Observable<boolean> {
    const role = this.getRole();
    const username = this.getUsername();
    if (!username) return of(false);

    let url = `${this.BASE}/employee/login`;
    let body: any = { username, password };

    if (role === 'customer') {
      url = `${this.BASE}/customer/login`;
      body = { email: username, password };
    } else if (role === 'manager') {
      url = `${this.BASE}/manager/login`;
      body = { username, password };
    }

    return this.http.post<ApiResponse<LoginData>>(url, body).pipe(
      map(res => !!res && !!res.data && !!res.data.token),
      catchError(() => of(false))
    );
  }

  private saveSession(data: LoginData, roleLabel: string): void {
    localStorage.setItem('token', data.token);
    localStorage.setItem('role', roleLabel);
    localStorage.setItem('serverRole', data.role);   // e.g. ROLE_EMPLOYEE
    localStorage.setItem('username', data.username);
    localStorage.setItem('userId', String(data.userId));
  }

  isLoggedIn(): boolean { return !!localStorage.getItem('token'); }

  getRole(): string | null { return localStorage.getItem('role'); }

  getServerRole(): string | null { return localStorage.getItem('serverRole'); }

  getUsername(): string | null { return localStorage.getItem('username'); }

  getUserId(): number | null {
    const id = localStorage.getItem('userId');
    return id ? +id : null;
  }

  getToken(): string | null { return localStorage.getItem('token'); }

  logout(): void {
    const role = this.getRole();
    localStorage.clear();
    if (role === 'customer') {
      this.router.navigate(['/customer/login']);
    } else if (role === 'manager') {
      this.router.navigate(['/manager/login']);
    } else {
      this.router.navigate(['/auth/login']);
    }
  }
}
