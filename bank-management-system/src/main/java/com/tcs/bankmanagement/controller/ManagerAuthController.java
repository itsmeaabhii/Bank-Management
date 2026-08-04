package com.tcs.bankmanagement.controller;

import com.tcs.bankmanagement.dto.request.ManagerLoginRequest;
import com.tcs.bankmanagement.dto.response.ApiResponse;
import com.tcs.bankmanagement.dto.response.LoginResponse;
import com.tcs.bankmanagement.service.ManagerAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
public class ManagerAuthController {

    private final ManagerAuthService managerAuthService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody ManagerLoginRequest request) {
        LoginResponse response = managerAuthService.login(request);
        return ResponseEntity.ok(ApiResponse.of("Login successful", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // Stateless JWT: no server-side session to invalidate; client discards the token.
        return ResponseEntity.ok(ApiResponse.of("Logout successful"));
    }
}
