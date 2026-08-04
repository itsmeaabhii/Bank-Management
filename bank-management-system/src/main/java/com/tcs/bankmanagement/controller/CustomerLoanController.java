package com.tcs.bankmanagement.controller;

import com.tcs.bankmanagement.dto.request.LoanApplicationRequest;
import com.tcs.bankmanagement.dto.response.ApiResponse;
import com.tcs.bankmanagement.dto.response.LoanResponse;
import com.tcs.bankmanagement.security.UserPrincipal;
import com.tcs.bankmanagement.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CUSTOMER: apply for a loan and view your own applications.
 * Nested under /api/customer/** so it's covered by the existing CUSTOMER
 * security rule — no new matcher needed.
 */
@RestController
@RequestMapping("/api/customer/loans")
@RequiredArgsConstructor
public class CustomerLoanController {

    private final LoanService loanService;

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<LoanResponse>> apply(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody LoanApplicationRequest request) {
        LoanResponse response = loanService.applyForLoan(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of("Loan application submitted successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getMyLoans(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.of("Loan applications retrieved successfully", loanService.getMyLoans(principal.getId())));
    }
}
