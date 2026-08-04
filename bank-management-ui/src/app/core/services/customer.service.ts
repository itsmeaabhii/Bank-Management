import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Customer, CustomerCreateRequest, CustomerUpdateRequest } from '../models/customer.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private readonly API = '/api/employees/customers';
  private http = inject(HttpClient);

  getAll(): Observable<Customer[]> {
    return this.http.get<ApiResponse<Customer[]>>(this.API).pipe(map(r => r.data));
  }

  getById(id: number): Observable<Customer> {
    return this.http.get<ApiResponse<Customer>>(`${this.API}/${id}`).pipe(map(r => r.data));
  }

  create(customer: CustomerCreateRequest): Observable<Customer> {
    return this.http.post<ApiResponse<Customer>>(this.API, customer).pipe(map(r => r.data));
  }

  update(id: number, customer: CustomerUpdateRequest): Observable<Customer> {
    return this.http.put<ApiResponse<Customer>>(`${this.API}/${id}`, customer).pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.API}/${id}`).pipe(map(() => undefined));
  }

  search(keyword: string): Observable<Customer[]> {
    return this.http
      .get<ApiResponse<Customer[]>>(`${this.API}/search`, { params: { keyword } })
      .pipe(map(r => r.data));
  }
}
