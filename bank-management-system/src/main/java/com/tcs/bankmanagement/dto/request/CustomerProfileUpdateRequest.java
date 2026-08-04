package com.tcs.bankmanagement.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Used by a CUSTOMER to update their own profile.
 * Only email, phone, and address are editable.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerProfileUpdateRequest {

    @Email(message = "Email must be valid")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phoneNumber;

    private String address;
}
