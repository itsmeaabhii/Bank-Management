import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Employee, EmployeeCreateRequest, EmployeeUpdateRequest } from '../models/employee.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private readonly API = '/api/managers/employees';
  private http = inject(HttpClient);

  getAll(): Observable<Employee[]> {
    return this.http.get<ApiResponse<Employee[]>>(this.API).pipe(map(r => r.data));
  }

  getById(id: number): Observable<Employee> {
    return this.http.get<ApiResponse<Employee>>(`${this.API}/${id}`).pipe(map(r => r.data));
  }

  create(employee: EmployeeCreateRequest): Observable<Employee> {
    return this.http.post<ApiResponse<Employee>>(this.API, employee).pipe(map(r => r.data));
  }

  update(id: number, employee: EmployeeUpdateRequest): Observable<Employee> {
    return this.http.put<ApiResponse<Employee>>(`${this.API}/${id}`, employee).pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.API}/${id}`).pipe(map(() => undefined));
  }
}
