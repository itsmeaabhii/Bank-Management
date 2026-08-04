package com.tcs.bankmanagement.repository;

import com.tcs.bankmanagement.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> findByCustomerId(Long customerId);

    Optional<Account> findByCustomerEmail(String email);

    boolean existsByAccountNumber(String accountNumber);
}
