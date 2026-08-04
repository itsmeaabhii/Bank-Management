package com.tcs.bankmanagement.mapper;

import com.tcs.bankmanagement.dto.response.LoanResponse;
import com.tcs.bankmanagement.entity.Loan;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    public LoanResponse toResponse(Loan loan) {
        if (loan == null) {
            return null;
        }
        return LoanResponse.builder()
                .id(loan.getId())
                .customerId(loan.getCustomer().getId())
                .customerName(loan.getCustomer().getFirstName() + " " + loan.getCustomer().getLastName())
                .loanType(loan.getLoanType())
                .principalAmount(loan.getPrincipalAmount())
                .tenureMonths(loan.getTenureMonths())
                .interestRate(loan.getInterestRate())
                .emiAmount(loan.getEmiAmount())
                .status(loan.getStatus())
                .purpose(loan.getPurpose())
                .rejectionReason(loan.getRejectionReason())
                .decidedByRole(loan.getDecidedByRole())
                .decidedByUsername(loan.getDecidedByUsername())
                .appliedDate(loan.getAppliedDate())
                .decisionDate(loan.getDecisionDate())
                .build();
    }
}
