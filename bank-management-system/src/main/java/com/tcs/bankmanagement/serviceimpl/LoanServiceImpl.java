package com.tcs.bankmanagement.serviceimpl;

import com.tcs.bankmanagement.dto.request.LoanApplicationRequest;
import com.tcs.bankmanagement.dto.request.LoanApprovalRequest;
import com.tcs.bankmanagement.dto.request.LoanRejectionRequest;
import com.tcs.bankmanagement.dto.response.LoanResponse;
import com.tcs.bankmanagement.entity.Account;
import com.tcs.bankmanagement.entity.Customer;
import com.tcs.bankmanagement.entity.Loan;
import com.tcs.bankmanagement.entity.Transaction;
import com.tcs.bankmanagement.entity.enums.LoanStatus;
import com.tcs.bankmanagement.entity.enums.TransactionType;
import com.tcs.bankmanagement.exception.InvalidLoanStateException;
import com.tcs.bankmanagement.exception.ResourceNotFoundException;
import com.tcs.bankmanagement.mapper.LoanMapper;
import com.tcs.bankmanagement.repository.AccountRepository;
import com.tcs.bankmanagement.repository.CustomerRepository;
import com.tcs.bankmanagement.repository.LoanRepository;
import com.tcs.bankmanagement.repository.TransactionRepository;
import com.tcs.bankmanagement.service.LoanService;
import com.tcs.bankmanagement.util.LoanCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LoanMapper loanMapper;

    @Override
    public LoanResponse applyForLoan(Long customerId, LoanApplicationRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        Loan loan = Loan.builder()
                .customer(customer)
                .loanType(request.getLoanType())
                .principalAmount(request.getPrincipalAmount())
                .tenureMonths(request.getTenureMonths())
                .purpose(request.getPurpose())
                .status(LoanStatus.PENDING)
                .build();

        Loan saved = loanRepository.save(loan);
        return loanMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getMyLoans(Long customerId) {
        return loanRepository.findByCustomerIdOrderByAppliedDateDesc(customerId).stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getAllLoans(LoanStatus statusFilter) {
        List<Loan> loans = statusFilter != null
                ? loanRepository.findByStatusOrderByAppliedDateDesc(statusFilter)
                : loanRepository.findAll();
        return loans.stream().map(loanMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long id) {
        return loanMapper.toResponse(findLoanOrThrow(id));
    }

    @Override
    public LoanResponse approveLoan(Long id, String approverRole, String approverUsername, LoanApprovalRequest request) {
        Loan loan = findLoanOrThrow(id);

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new InvalidLoanStateException(
                    "Only a PENDING loan can be approved (current status: " + loan.getStatus() + ")");
        }

        BigDecimal emi = LoanCalculator.calculateEmi(
                loan.getPrincipalAmount(), request.getInterestRate(), loan.getTenureMonths());

        loan.setInterestRate(request.getInterestRate());
        loan.setEmiAmount(emi);
        loan.setStatus(LoanStatus.APPROVED);
        loan.setDecidedByRole(approverRole);
        loan.setDecidedByUsername(approverUsername);
        loan.setDecisionDate(LocalDateTime.now());

        // Disburse: credit the customer's account and log it as a transaction
        Account account = accountRepository.findByCustomerId(loan.getCustomer().getId())
                .orElseThrow(() -> new ResourceNotFoundException("No account found for this customer"));

        BigDecimal newBalance = account.getBalance().add(loan.getPrincipalAmount());
        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .transactionType(TransactionType.LOAN_DISBURSEMENT)
                .amount(loan.getPrincipalAmount())
                .balanceAfter(newBalance)
                .description(loan.getLoanType() + " loan disbursement (Loan #" + loan.getId() + ")")
                .build();
        transactionRepository.save(transaction);

        Loan saved = loanRepository.save(loan);
        return loanMapper.toResponse(saved);
    }

    @Override
    public LoanResponse rejectLoan(Long id, String approverRole, String approverUsername, LoanRejectionRequest request) {
        Loan loan = findLoanOrThrow(id);

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new InvalidLoanStateException(
                    "Only a PENDING loan can be rejected (current status: " + loan.getStatus() + ")");
        }

        loan.setStatus(LoanStatus.REJECTED);
        loan.setRejectionReason(request.getRejectionReason());
        loan.setDecidedByRole(approverRole);
        loan.setDecidedByUsername(approverUsername);
        loan.setDecisionDate(LocalDateTime.now());

        Loan saved = loanRepository.save(loan);
        return loanMapper.toResponse(saved);
    }

    private Loan findLoanOrThrow(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + id));
    }
}
