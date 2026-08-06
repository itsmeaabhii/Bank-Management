import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CustomerService } from '../../../core/services/customer.service';
import { AccountType, AccountStatus } from '../../../core/models/customer.model';
import { NgFor } from '@angular/common';
import { CustomValidators } from '../../../core/validators/custom-validators';

@Component({
  selector: 'app-customer-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, NgFor],
  templateUrl: './customer-form.component.html',
  styleUrl: './customer-form.component.css'
})
export class CustomerFormComponent implements OnInit {
  fb = inject(FormBuilder);
  router = inject(Router);
  route = inject(ActivatedRoute);
  customerSvc = inject(CustomerService);

  isEdit = false;
  customerId?: number;
  loading = false;
  error = '';

  accountTypes: AccountType[] = ['SAVINGS', 'CURRENT', 'FIXED_DEPOSIT'];
  accountStatuses: AccountStatus[] = ['ACTIVE', 'INACTIVE', 'SUSPENDED', 'CLOSED'];

  /** Full create form — all required fields for CustomerCreateRequest */
  createForm = this.fb.group({
    ssnId:          ['', Validators.required],
    firstName:      ['', [Validators.required, Validators.minLength(2), CustomValidators.name()]],
    lastName:       ['', [Validators.required, Validators.minLength(2), CustomValidators.name()]],
    email:          ['', [Validators.required, Validators.email]],
    password:       ['', [Validators.required, Validators.minLength(10),
                          Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*(),.?":{}|<>_\-]).{10,}$/)]],
    dateOfBirth:    ['', [Validators.required, CustomValidators.noFutureDate()]],
    address:        ['', [Validators.required, Validators.minLength(5)]],
    phoneNumber:    ['', [Validators.required, CustomValidators.phone()]],
    aadharNumber:   ['', [Validators.required, CustomValidators.aadhaar()]],
    panNumber:      ['', [Validators.required, CustomValidators.pan()]],
    accountType:    ['' as AccountType, Validators.required],
    openingBalance: [0, [Validators.required, Validators.min(0)]],
    accountStatus:  ['' as AccountStatus, Validators.required]
  });

  /** Sparse update form — only editable fields for CustomerUpdateRequest */
  editForm = this.fb.group({
    firstName:     ['', [Validators.required, Validators.minLength(2), CustomValidators.name()]],
    lastName:      ['', [Validators.required, Validators.minLength(2), CustomValidators.name()]],
    email:         ['', [Validators.required, Validators.email]],
    phoneNumber:   ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
    address:       ['', [Validators.required, Validators.minLength(5)]],
    accountStatus: ['' as AccountStatus, Validators.required]
  });

  get form() { return this.isEdit ? this.editForm : this.createForm; }
  get f()    { return this.form.controls; }

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit = true;
      this.customerId = +id;
      this.customerSvc.getById(this.customerId).subscribe({
        next: (c) => this.editForm.patchValue({
          firstName:     c.firstName,
          lastName:      c.lastName,
          email:         c.email,
          phoneNumber:   c.phoneNumber,
          address:       c.address,
          accountStatus: c.account?.accountStatus
        }),
        error: () => this.error = 'Failed to load customer data.'
      });
    }
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading = true;
    this.error = '';

    const request = this.isEdit
      ? this.customerSvc.update(this.customerId!, this.editForm.value as any)
      : this.customerSvc.create(this.createForm.value as any);

    request.subscribe({
      next: () => this.router.navigate(['/customers']),
      error: (err) => {
        this.error = err?.error?.message ?? (this.isEdit ? 'Update failed.' : 'Registration failed.');
        this.loading = false;
      }
    });
  }
}
