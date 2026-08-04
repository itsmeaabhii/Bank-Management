package com.tcs.bankmanagement.service;

import com.tcs.bankmanagement.dto.response.TransactionResponse;

import java.util.List;

public interface TransactionService {

    List<TransactionResponse> getTransactionHistory(Long customerId);
}
