package com.tcs.bankmanagement.repository;

import com.tcs.bankmanagement.entity.Loan;
import com.tcs.bankmanagement.entity.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByCustomerIdOrderByAppliedDateDesc(Long customerId);

    List<Loan> findByStatusOrderByAppliedDateDesc(LoanStatus status);
}
