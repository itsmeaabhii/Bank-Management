package com.tcs.bankmanagement.service;

import com.tcs.bankmanagement.dto.request.CustomerCreateRequest;
import com.tcs.bankmanagement.dto.request.CustomerLoginRequest;
import com.tcs.bankmanagement.dto.request.CustomerProfileUpdateRequest;
import com.tcs.bankmanagement.dto.request.CustomerUpdateRequest;
import com.tcs.bankmanagement.dto.response.CustomerResponse;
import com.tcs.bankmanagement.dto.response.LoginResponse;

import java.util.List;

public interface CustomerService {

    // ---- Authentication ----
    LoginResponse login(CustomerLoginRequest request);

    // ---- Employee-facing management ----
    CustomerResponse createCustomer(CustomerCreateRequest request);

    List<CustomerResponse> getAllCustomers();

    CustomerResponse getCustomerById(Long id);

    CustomerResponse updateCustomerByEmployee(Long id, CustomerUpdateRequest request);

    void deleteCustomer(Long id);

    List<CustomerResponse> searchCustomers(String keyword);

    // ---- Customer self-service ----
    CustomerResponse getOwnProfile(Long customerId);

    CustomerResponse updateOwnProfile(Long customerId, CustomerProfileUpdateRequest request);
}
