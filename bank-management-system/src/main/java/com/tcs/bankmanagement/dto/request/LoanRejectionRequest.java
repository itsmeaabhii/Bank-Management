package com.tcs.bankmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanRejectionRequest {

    @NotBlank(message = "A rejection reason is required")
    private String rejectionReason;
}
