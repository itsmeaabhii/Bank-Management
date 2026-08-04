package com.tcs.bankmanagement.service;

import com.tcs.bankmanagement.dto.request.DepositRequest;
import com.tcs.bankmanagement.dto.request.TransferRequest;
import com.tcs.bankmanagement.dto.request.WithdrawRequest;
import com.tcs.bankmanagement.dto.response.BalanceResponse;
import com.tcs.bankmanagement.dto.response.TransactionResponse;

public interface AccountService {

    BalanceResponse getBalance(Long customerId);

    TransactionResponse deposit(Long customerId, DepositRequest request);

    TransactionResponse withdraw(Long customerId, WithdrawRequest request);

    TransactionResponse transfer(Long customerId, TransferRequest request);
}
