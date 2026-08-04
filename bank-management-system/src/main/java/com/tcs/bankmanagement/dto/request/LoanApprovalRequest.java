package com.tcs.bankmanagement.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanApprovalRequest {

    /** Annual interest rate as a percentage, e.g. 10.5 means 10.5%. Set manually by the reviewer. */
    @NotNull(message = "Interest rate is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Interest rate cannot be negative")
    @DecimalMax(value = "50.0", message = "Interest rate seems unreasonably high — double check it")
    private BigDecimal interestRate;
}
