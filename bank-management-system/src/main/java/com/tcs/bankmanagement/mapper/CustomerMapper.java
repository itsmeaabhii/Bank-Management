package com.tcs.bankmanagement.mapper;

import com.tcs.bankmanagement.dto.response.CustomerResponse;
import com.tcs.bankmanagement.entity.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerMapper {

    private final AccountMapper accountMapper;

    public CustomerResponse toResponse(Customer customer) {
        if (customer == null) {
            return null;
        }
        return CustomerResponse.builder()
                .id(customer.getId())
                .ssnId(customer.getSsnId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .dateOfBirth(customer.getDateOfBirth())
                .address(customer.getAddress())
                .phoneNumber(customer.getPhoneNumber())
                .aadharNumber(customer.getAadharNumber())
                .panNumber(customer.getPanNumber())
                .account(accountMapper.toResponse(customer.getAccount()))
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}
