package com.tcs.bankmanagement.dto.response;

import com.tcs.bankmanagement.entity.enums.AccountStatus;
import com.tcs.bankmanagement.entity.enums.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponse {

    private Long id;
    private String accountNumber;
    private String ifscCode;
    private AccountType accountType;
    private BigDecimal balance;
    private AccountStatus accountStatus;
}
