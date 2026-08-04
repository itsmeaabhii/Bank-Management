package com.tcs.bankmanagement.dto.request;

import com.tcs.bankmanagement.entity.enums.AccountStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Used by an EMPLOYEE to update a customer.
 * Deliberately excludes SSN, PAN, Aadhar, and Account Number — those are immutable
 * once the customer is registered.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUpdateRequest {

    private String firstName;

    private String lastName;

    @Email(message = "Email must be valid")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phoneNumber;

    private String address;

    private AccountStatus accountStatus;
}
