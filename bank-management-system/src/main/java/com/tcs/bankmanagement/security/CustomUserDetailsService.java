package com.tcs.bankmanagement.security;

import com.tcs.bankmanagement.repository.CustomerRepository;
import com.tcs.bankmanagement.repository.EmployeeRepository;
import com.tcs.bankmanagement.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Resolves a Spring Security principal from the Manager table (by username), the
 * Employee table (by username), or the Customer table (by email) — all three
 * roles authenticate through the same filter chain but with different identifiers.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final ManagerRepository managerRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        return managerRepository.findByUsername(identifier)
                .map(UserPrincipal::fromManager)
                .or(() -> employeeRepository.findByUsername(identifier).map(UserPrincipal::fromEmployee))
                .or(() -> customerRepository.findByEmail(identifier).map(UserPrincipal::fromCustomer))
                .orElseThrow(() -> new UsernameNotFoundException("No user found with identifier: " + identifier));
    }
}
