package com.tcs.bankmanagement.mapper;

import com.tcs.bankmanagement.dto.response.TransactionResponse;
import com.tcs.bankmanagement.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        return TransactionResponse.builder()
                .id(transaction.getId())
                .transactionType(transaction.getTransactionType())
                .amount(transaction.getAmount())
                .balanceAfter(transaction.getBalanceAfter())
                .description(transaction.getDescription())
                .relatedAccountNumber(transaction.getRelatedAccountNumber())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }
}
