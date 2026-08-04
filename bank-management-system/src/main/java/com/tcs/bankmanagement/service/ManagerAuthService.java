package com.tcs.bankmanagement.service;

import com.tcs.bankmanagement.dto.request.ManagerLoginRequest;
import com.tcs.bankmanagement.dto.response.LoginResponse;

public interface ManagerAuthService {

    LoginResponse login(ManagerLoginRequest request);
}
