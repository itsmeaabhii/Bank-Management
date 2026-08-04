package com.tcs.bankmanagement.controller;

import com.tcs.bankmanagement.dto.request.CustomerProfileUpdateRequest;
import com.tcs.bankmanagement.dto.response.ApiResponse;
import com.tcs.bankmanagement.dto.response.CustomerResponse;
import com.tcs.bankmanagement.security.UserPrincipal;
import com.tcs.bankmanagement.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/profile")
@RequiredArgsConstructor
public class CustomerProfileController {

    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.of("Profile retrieved successfully", customerService.getOwnProfile(principal.getId())));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CustomerProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Profile updated successfully", customerService.updateOwnProfile(principal.getId(), request)));
    }
}
