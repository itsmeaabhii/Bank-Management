package com.tcs.bankmanagement.service;

import com.tcs.bankmanagement.dto.request.LoanApplicationRequest;
import com.tcs.bankmanagement.dto.request.LoanApprovalRequest;
import com.tcs.bankmanagement.dto.request.LoanRejectionRequest;
import com.tcs.bankmanagement.dto.response.LoanResponse;
import com.tcs.bankmanagement.entity.enums.LoanStatus;

import java.util.List;

public interface LoanService {

    // ---- Customer ----
    LoanResponse applyForLoan(Long customerId, LoanApplicationRequest request);

    List<LoanResponse> getMyLoans(Long customerId);

    // ---- Employee / Manager review ----
    List<LoanResponse> getAllLoans(LoanStatus statusFilter);

    LoanResponse getLoanById(Long id);

    LoanResponse approveLoan(Long id, String approverRole, String approverUsername, LoanApprovalRequest request);

    LoanResponse rejectLoan(Long id, String approverRole, String approverUsername, LoanRejectionRequest request);
}
