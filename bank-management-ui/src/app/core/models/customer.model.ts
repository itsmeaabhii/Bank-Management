export interface AccountInfo {
  id?: number;
  accountNumber: string;
  ifscCode: string;
  accountType: AccountType;
  balance: number;
  accountStatus: AccountStatus;
}

export type AccountType = 'SAVINGS' | 'CURRENT' | 'FIXED_DEPOSIT';
export type AccountStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED' | 'CLOSED';

export interface Customer {
  id?: number;
  ssnId: string;
  firstName: string;
  lastName: string;
  email: string;
  dateOfBirth: string;
  address: string;
  phoneNumber: string;
  aadharNumber: string;
  panNumber: string;
  account?: AccountInfo;
  createdAt?: string;
  updatedAt?: string;
}

/** Sent to POST /api/employees/customers */
export interface CustomerCreateRequest {
  ssnId: string;
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  dateOfBirth: string;
  address: string;
  phoneNumber: string;
  aadharNumber: string;
  panNumber: string;
  accountType: AccountType;
  openingBalance: number;
  accountStatus: AccountStatus;
}

/** Sent to PUT /api/employees/customers/{id} */
export interface CustomerUpdateRequest {
  firstName?: string;
  lastName?: string;
  email?: string;
  phoneNumber?: string;
  address?: string;
  accountStatus?: AccountStatus;
}

