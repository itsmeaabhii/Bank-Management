package com.tcs.bankmanagement.service;

import com.tcs.bankmanagement.dto.request.EmployeeCreateRequest;
import com.tcs.bankmanagement.dto.request.EmployeeUpdateRequest;
import com.tcs.bankmanagement.dto.response.EmployeeResponse;

import java.util.List;

/**
 * Employee management — used by MANAGER only. (Employee's own login lives in
 * EmployeeAuthService; this is the manager-side CRUD surface.)
 */
public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeCreateRequest request);

    List<EmployeeResponse> getAllEmployees();

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request);

    void deleteEmployee(Long id);
}
