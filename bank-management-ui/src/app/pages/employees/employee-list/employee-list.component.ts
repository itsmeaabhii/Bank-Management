import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EmployeeService } from '../../../core/services/employee.service';
import { Employee } from '../../../core/models/employee.model';
import { DatePipe, TitleCasePipe } from '@angular/common';

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [RouterLink, DatePipe, TitleCasePipe],
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.css'
})
export class EmployeeListComponent implements OnInit {
  employeeSvc = inject(EmployeeService);

  employees: Employee[] = [];
  filtered: Employee[] = [];
  loading = true;
  error = '';
  successMsg = '';
  searchTerm = '';

  ngOnInit() { this.load(); }

  load() {
    this.loading = true;
    this.employeeSvc.getAll().subscribe({
      next: (data) => {
        this.employees = data;
        this.filtered = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load employees. Please check backend connection.';
        this.loading = false;
      }
    });
  }

  search(term: string) {
    this.searchTerm = term;
    const t = term.toLowerCase();
    this.filtered = this.employees.filter(e =>
      e.username.toLowerCase().includes(t) ||
      e.role.toLowerCase().includes(t)
    );
  }

  delete(id: number) {
    if (!confirm('Are you sure you want to delete this employee?')) return;
    this.employeeSvc.delete(id).subscribe({
      next: () => {
        this.successMsg = 'Employee deleted successfully.';
        this.load();
        setTimeout(() => this.successMsg = '', 3000);
      },
      error: () => this.error = 'Failed to delete employee.'
    });
  }
}
