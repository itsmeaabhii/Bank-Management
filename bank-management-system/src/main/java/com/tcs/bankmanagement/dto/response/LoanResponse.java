package com.tcs.bankmanagement.dto.response;

import com.tcs.bankmanagement.entity.enums.LoanStatus;
import com.tcs.bankmanagement.entity.enums.LoanType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private LoanType loanType;
    private BigDecimal principalAmount;
    private Integer tenureMonths;
    private BigDecimal interestRate;
    private BigDecimal emiAmount;
    private LoanStatus status;
    private String purpose;
    private String rejectionReason;
    private String decidedByRole;
    private String decidedByUsername;
    private LocalDateTime appliedDate;
    private LocalDateTime decisionDate;
}
