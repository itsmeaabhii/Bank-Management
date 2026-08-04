package com.tcs.bankmanagement.mapper;

import com.tcs.bankmanagement.dto.response.AccountResponse;
import com.tcs.bankmanagement.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {
        if (account == null) {
            return null;
        }
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .ifscCode(account.getIfscCode())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .accountStatus(account.getAccountStatus())
                .build();
    }
}
