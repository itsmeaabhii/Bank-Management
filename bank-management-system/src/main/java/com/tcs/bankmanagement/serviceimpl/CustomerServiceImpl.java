package com.tcs.bankmanagement.serviceimpl;

import com.tcs.bankmanagement.dto.request.CustomerCreateRequest;
import com.tcs.bankmanagement.dto.request.CustomerLoginRequest;
import com.tcs.bankmanagement.dto.request.CustomerProfileUpdateRequest;
import com.tcs.bankmanagement.dto.request.CustomerUpdateRequest;
import com.tcs.bankmanagement.dto.response.CustomerResponse;
import com.tcs.bankmanagement.dto.response.LoginResponse;
import com.tcs.bankmanagement.entity.Account;
import com.tcs.bankmanagement.entity.Customer;
import com.tcs.bankmanagement.exception.DuplicateResourceException;
import com.tcs.bankmanagement.exception.ResourceNotFoundException;
import com.tcs.bankmanagement.mapper.CustomerMapper;
import com.tcs.bankmanagement.repository.CustomerRepository;
import com.tcs.bankmanagement.security.JwtTokenProvider;
import com.tcs.bankmanagement.security.UserPrincipal;
import com.tcs.bankmanagement.service.CustomerService;
import com.tcs.bankmanagement.util.AccountNumberGenerator;
import com.tcs.bankmanagement.util.BankConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final CustomerMapper customerMapper;
    private final AccountNumberGenerator accountNumberGenerator;

    // ==========================================================
    // Authentication
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(CustomerLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(principal);

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .role(principal.getRole())
                .userId(principal.getId())
                .username(principal.getUsername())
                .expiresInMs(jwtTokenProvider.getExpirationMs())
                .build();
    }

    // ==========================================================
    // Employee-facing management
    // ==========================================================

    @Override
    public CustomerResponse createCustomer(CustomerCreateRequest request) {
        if (customerRepository.existsBySsnId(request.getSsnId())) {
            throw new DuplicateResourceException("A customer with SSN '" + request.getSsnId() + "' already exists");
        }
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A customer with email '" + request.getEmail() + "' already exists");
        }
        if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("A customer with phone number '" + request.getPhoneNumber() + "' already exists");
        }
        if (customerRepository.existsByAadharNumber(request.getAadharNumber())) {
            throw new DuplicateResourceException("A customer with Aadhar number '" + request.getAadharNumber() + "' already exists");
        }
        if (customerRepository.existsByPanNumber(request.getPanNumber())) {
            throw new DuplicateResourceException("A customer with PAN number '" + request.getPanNumber() + "' already exists");
        }

        Customer customer = Customer.builder()
                .ssnId(request.getSsnId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .dateOfBirth(request.getDateOfBirth())
                .address(request.getAddress())
                .phoneNumber(request.getPhoneNumber())
                .aadharNumber(request.getAadharNumber())
                .panNumber(request.getPanNumber())
                .build();

        Account account = Account.builder()
                .accountNumber(accountNumberGenerator.generate())
                .ifscCode(BankConstants.IFSC_CODE)
                .accountType(request.getAccountType())
                .balance(request.getOpeningBalance())
                .accountStatus(request.getAccountStatus())
                .customer(customer)
                .build();

        customer.setAccount(account);

        Customer saved = customerRepository.save(customer);
        return customerMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        return customerMapper.toResponse(findCustomerOrThrow(id));
    }

    @Override
    public CustomerResponse updateCustomerByEmployee(Long id, CustomerUpdateRequest request) {
        Customer customer = findCustomerOrThrow(id);

        if (request.getFirstName() != null) {
            customer.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            customer.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(customer.getEmail())) {
            if (customerRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("A customer with email '" + request.getEmail() + "' already exists");
            }
            customer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(customer.getPhoneNumber())) {
            if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new DuplicateResourceException("A customer with phone number '" + request.getPhoneNumber() + "' already exists");
            }
            customer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getAddress() != null) {
            customer.setAddress(request.getAddress());
        }
        if (request.getAccountStatus() != null) {
            Account account = customer.getAccount();
            if (account == null) {
                throw new ResourceNotFoundException("This customer does not have an associated account");
            }
            account.setAccountStatus(request.getAccountStatus());
        }

        Customer saved = customerRepository.save(customer);
        return customerMapper.toResponse(saved);
    }

    @Override
    public void deleteCustomer(Long id) {
        Customer customer = findCustomerOrThrow(id);
        customerRepository.delete(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> searchCustomers(String keyword) {
        return customerRepository.search(keyword).stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    // ==========================================================
    // Customer self-service
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getOwnProfile(Long customerId) {
        return customerMapper.toResponse(findCustomerOrThrow(customerId));
    }

    @Override
    public CustomerResponse updateOwnProfile(Long customerId, CustomerProfileUpdateRequest request) {
        Customer customer = findCustomerOrThrow(customerId);

        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(customer.getEmail())) {
            if (customerRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("A customer with email '" + request.getEmail() + "' already exists");
            }
            customer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(customer.getPhoneNumber())) {
            if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new DuplicateResourceException("A customer with phone number '" + request.getPhoneNumber() + "' already exists");
            }
            customer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getAddress() != null) {
            customer.setAddress(request.getAddress());
        }

        Customer saved = customerRepository.save(customer);
        return customerMapper.toResponse(saved);
    }

    // ==========================================================
    // Helpers
    // ==========================================================

    private Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }
}
