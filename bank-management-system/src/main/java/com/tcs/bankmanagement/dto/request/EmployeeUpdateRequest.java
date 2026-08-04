package com.tcs.bankmanagement.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Sparse update used by a MANAGER to modify an employee's login credentials.
 * Both fields are optional — only the ones supplied are changed. Format
 * constraints are automatically skipped by Bean Validation when a field is null.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeUpdateRequest {

    @Pattern(regexp = "^[a-zA-Z0-9]{8,}$", message = "Username must be at least 8 alphanumeric characters")
    private String username;

    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*(),.?\":{}|<>_\\-]).{10,}$",
            message = "Password must be at least 10 characters and include an uppercase letter, a lowercase letter, a digit, and a special character"
    )
    private String password;
}
