export interface Employee {
  id?: number;
  username: string;
  role: string;
  createdAt?: string;
}

/** Sent to POST /api/managers/employees */
export interface EmployeeCreateRequest {
  username: string;
  password: string;
}

/** Sent to PUT /api/managers/employees/{id} */
export interface EmployeeUpdateRequest {
  username?: string;
  password?: string;
}

