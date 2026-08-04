package com.tcs.bankmanagement.controller;

import com.tcs.bankmanagement.dto.request.DepositRequest;
import com.tcs.bankmanagement.dto.request.TransferRequest;
import com.tcs.bankmanagement.dto.request.WithdrawRequest;
import com.tcs.bankmanagement.dto.response.ApiResponse;
import com.tcs.bankmanagement.dto.response.BalanceResponse;
import com.tcs.bankmanagement.dto.response.TransactionResponse;
import com.tcs.bankmanagement.security.UserPrincipal;
import com.tcs.bankmanagement.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<BalanceResponse>> getBalance(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.of("Balance retrieved successfully", accountService.getBalance(principal.getId())));
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody DepositRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Deposit successful", accountService.deposit(principal.getId(), request)));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WithdrawRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Withdrawal successful", accountService.withdraw(principal.getId(), request)));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(ApiResponse.of("Transfer successful", accountService.transfer(principal.getId(), request)));
    }
}
