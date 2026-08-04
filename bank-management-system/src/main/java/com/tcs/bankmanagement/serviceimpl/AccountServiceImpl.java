package com.tcs.bankmanagement.serviceimpl;

import com.tcs.bankmanagement.dto.request.DepositRequest;
import com.tcs.bankmanagement.dto.request.TransferRequest;
import com.tcs.bankmanagement.dto.request.WithdrawRequest;
import com.tcs.bankmanagement.dto.response.BalanceResponse;
import com.tcs.bankmanagement.dto.response.TransactionResponse;
import com.tcs.bankmanagement.entity.Account;
import com.tcs.bankmanagement.entity.Transaction;
import com.tcs.bankmanagement.entity.enums.TransactionType;
import com.tcs.bankmanagement.exception.InsufficientBalanceException;
import com.tcs.bankmanagement.exception.InvalidTransactionException;
import com.tcs.bankmanagement.exception.ResourceNotFoundException;
import com.tcs.bankmanagement.mapper.TransactionMapper;
import com.tcs.bankmanagement.repository.AccountRepository;
import com.tcs.bankmanagement.repository.TransactionRepository;
import com.tcs.bankmanagement.service.AccountService;
import com.tcs.bankmanagement.util.ValidationConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    @Transactional(readOnly = true)
    public BalanceResponse getBalance(Long customerId) {
        Account account = findAccountByCustomerOrThrow(customerId);
        return new BalanceResponse(account.getAccountNumber(), account.getBalance());
    }

    @Override
    public TransactionResponse deposit(Long customerId, DepositRequest request) {
        Account account = findAccountByCustomerOrThrow(customerId);

        BigDecimal newBalance = account.getBalance().add(request.getAmount());
        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .transactionType(TransactionType.DEPOSIT)
                .amount(request.getAmount())
                .balanceAfter(newBalance)
                .description(request.getDescription() != null ? request.getDescription() : "Deposit")
                .build();

        Transaction saved = transactionRepository.save(transaction);
        return transactionMapper.toResponse(saved);
    }

    @Override
    public TransactionResponse withdraw(Long customerId, WithdrawRequest request) {
        Account account = findAccountByCustomerOrThrow(customerId);

        if (request.getAmount().compareTo(ValidationConstants.MIN_WITHDRAWAL_AMOUNT) < 0) {
            throw new InvalidTransactionException(
                    "Withdrawal amount must be at least " + ValidationConstants.MIN_WITHDRAWAL_AMOUNT);
        }

        BigDecimal newBalance = account.getBalance().subtract(request.getAmount());
        if (newBalance.compareTo(ValidationConstants.MIN_BALANCE_AFTER_TRANSACTION) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Remaining balance cannot drop below " + ValidationConstants.MIN_BALANCE_AFTER_TRANSACTION);
        }

        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .transactionType(TransactionType.WITHDRAWAL)
                .amount(request.getAmount())
                .balanceAfter(newBalance)
                .description(request.getDescription() != null ? request.getDescription() : "Withdrawal")
                .build();

        Transaction saved = transactionRepository.save(transaction);
        return transactionMapper.toResponse(saved);
    }

    @Override
    public TransactionResponse transfer(Long customerId, TransferRequest request) {
        Account source = findAccountByCustomerOrThrow(customerId);

        if (source.getAccountNumber().equals(request.getDestinationAccountNumber())) {
            throw new InvalidTransactionException("Cannot transfer to the same account");
        }

        Account destination = accountRepository.findByAccountNumber(request.getDestinationAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Destination account not found: " + request.getDestinationAccountNumber()));

        BigDecimal newSourceBalance = source.getBalance().subtract(request.getAmount());
        if (newSourceBalance.compareTo(ValidationConstants.MIN_BALANCE_AFTER_TRANSACTION) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Remaining balance cannot drop below " + ValidationConstants.MIN_BALANCE_AFTER_TRANSACTION);
        }

        BigDecimal newDestinationBalance = destination.getBalance().add(request.getAmount());

        source.setBalance(newSourceBalance);
        destination.setBalance(newDestinationBalance);
        accountRepository.save(source);
        accountRepository.save(destination);

        String description = request.getDescription() != null ? request.getDescription() : "Funds transfer";

        Transaction debit = Transaction.builder()
                .account(source)
                .transactionType(TransactionType.TRANSFER_DEBIT)
                .amount(request.getAmount())
                .balanceAfter(newSourceBalance)
                .description(description)
                .relatedAccountNumber(destination.getAccountNumber())
                .build();

        Transaction credit = Transaction.builder()
                .account(destination)
                .transactionType(TransactionType.TRANSFER_CREDIT)
                .amount(request.getAmount())
                .balanceAfter(newDestinationBalance)
                .description(description)
                .relatedAccountNumber(source.getAccountNumber())
                .build();

        transactionRepository.save(credit);
        Transaction savedDebit = transactionRepository.save(debit);

        return transactionMapper.toResponse(savedDebit);
    }

    private Account findAccountByCustomerOrThrow(Long customerId) {
        return accountRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("No account found for the current customer"));
    }
}
