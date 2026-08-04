package com.tcs.bankmanagement.serviceimpl;

import com.tcs.bankmanagement.dto.response.TransactionResponse;
import com.tcs.bankmanagement.entity.Account;
import com.tcs.bankmanagement.exception.ResourceNotFoundException;
import com.tcs.bankmanagement.mapper.TransactionMapper;
import com.tcs.bankmanagement.repository.AccountRepository;
import com.tcs.bankmanagement.repository.TransactionRepository;
import com.tcs.bankmanagement.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public List<TransactionResponse> getTransactionHistory(Long customerId) {
        Account account = accountRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("No account found for the current customer"));

        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(account.getId()).stream()
                .map(transactionMapper::toResponse)
                .toList();
    }
}
