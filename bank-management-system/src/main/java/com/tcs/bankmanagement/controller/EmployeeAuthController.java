package com.tcs.bankmanagement.controller;

import com.tcs.bankmanagement.dto.request.EmployeeLoginRequest;
import com.tcs.bankmanagement.dto.response.ApiResponse;
import com.tcs.bankmanagement.dto.response.LoginResponse;
import com.tcs.bankmanagement.service.EmployeeAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeAuthController {

    private final EmployeeAuthService employeeAuthService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody EmployeeLoginRequest request) {
        LoginResponse response = employeeAuthService.login(request);
        return ResponseEntity.ok(ApiResponse.of("Login successful", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // Stateless JWT: no server-side session to invalidate.
        // The client discards the token; a blacklist table can be added later if
        // server-side revocation becomes a requirement.
        return ResponseEntity.ok(ApiResponse.of("Logout successful"));
    }
}
