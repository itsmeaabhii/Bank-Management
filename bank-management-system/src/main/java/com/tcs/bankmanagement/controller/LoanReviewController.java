package com.tcs.bankmanagement.controller;

import com.tcs.bankmanagement.dto.request.LoanApprovalRequest;
import com.tcs.bankmanagement.dto.request.LoanRejectionRequest;
import com.tcs.bankmanagement.dto.response.ApiResponse;
import com.tcs.bankmanagement.dto.response.LoanResponse;
import com.tcs.bankmanagement.entity.enums.LoanStatus;
import com.tcs.bankmanagement.security.UserPrincipal;
import com.tcs.bankmanagement.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EMPLOYEE or MANAGER: review and decide on loan applications. Both roles
 * have identical access here — either one can approve or reject.
 */
@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanReviewController {

    private final LoanService loanService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getAllLoans(
            @RequestParam(required = false) LoanStatus status) {
        return ResponseEntity.ok(ApiResponse.of("Loans retrieved successfully", loanService.getAllLoans(status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.of("Loan retrieved successfully", loanService.getLoanById(id)));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<LoanResponse>> approveLoan(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody LoanApprovalRequest request) {
        LoanResponse response = loanService.approveLoan(id, principal.getRole(), principal.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.of("Loan approved and disbursed successfully", response));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<LoanResponse>> rejectLoan(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody LoanRejectionRequest request) {
        LoanResponse response = loanService.rejectLoan(id, principal.getRole(), principal.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.of("Loan rejected", response));
    }
}
