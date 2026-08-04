import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { EmployeeService } from '../../../core/services/employee.service';

@Component({
  selector: 'app-employee-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './employee-form.component.html',
  styleUrl: './employee-form.component.css'
})
export class EmployeeFormComponent implements OnInit {
  fb = inject(FormBuilder);
  router = inject(Router);
  route = inject(ActivatedRoute);
  employeeSvc = inject(EmployeeService);

  isEdit = false;
  employeeId?: number;
  loading = false;
  error = '';

  /** Password pattern: ≥10 chars, uppercase, lowercase, digit, special char */
  private pwdPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*(),.?":{}|<>_\-]).{10,}$/;

  form = this.fb.group({
    username: ['', [Validators.required, Validators.minLength(8), Validators.pattern(/^[a-zA-Z0-9]{8,}$/)]],
    password: ['', [Validators.required, Validators.minLength(10), Validators.pattern(this.pwdPattern)]]
  });

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit = true;
      this.employeeId = +id;
      this.employeeSvc.getById(this.employeeId).subscribe({
        next: (e) => {
          this.form.patchValue({ username: e.username });
          // Password is not returned from backend — clear the required validator for edit
          this.form.controls['password'].clearValidators();
          this.form.controls['password'].setValidators([Validators.pattern(this.pwdPattern)]);
          this.form.controls['password'].updateValueAndValidity();
        },
        error: () => this.error = 'Failed to load employee data.'
      });
    }
  }

  get f() { return this.form.controls; }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading = true;
    this.error = '';
    const data: any = {};
    if (this.form.value.username) data.username = this.form.value.username;
    if (this.form.value.password) data.password = this.form.value.password;

    const request = this.isEdit
      ? this.employeeSvc.update(this.employeeId!, data)
      : this.employeeSvc.create(data);

    request.subscribe({
      next: () => this.router.navigate(['/employees']),
      error: (err) => {
        this.error = err?.error?.message ?? (this.isEdit ? 'Update failed.' : 'Registration failed.');
        this.loading = false;
      }
    });
  }
}
