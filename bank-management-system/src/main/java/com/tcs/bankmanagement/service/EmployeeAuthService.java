package com.tcs.bankmanagement.service;

import com.tcs.bankmanagement.dto.request.EmployeeLoginRequest;
import com.tcs.bankmanagement.dto.response.LoginResponse;

public interface EmployeeAuthService {

    LoginResponse login(EmployeeLoginRequest request);
}
