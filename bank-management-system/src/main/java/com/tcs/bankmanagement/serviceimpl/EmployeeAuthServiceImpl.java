package com.tcs.bankmanagement.serviceimpl;

import com.tcs.bankmanagement.dto.request.EmployeeLoginRequest;
import com.tcs.bankmanagement.dto.response.LoginResponse;
import com.tcs.bankmanagement.entity.Employee;
import com.tcs.bankmanagement.repository.CustomerRepository;
import com.tcs.bankmanagement.repository.EmployeeRepository;
import com.tcs.bankmanagement.security.JwtTokenProvider;
import com.tcs.bankmanagement.security.UserPrincipal;
import com.tcs.bankmanagement.service.EmployeeAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeAuthServiceImpl implements EmployeeAuthService {

    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public LoginResponse login(EmployeeLoginRequest request) {
        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    if (customerRepository.findByEmail(request.getUsername()).isPresent()) {
                        return new BadCredentialsException("Customers must log in through the Customer Login page.");
                    }
                    return new BadCredentialsException("Invalid username or password");
                });

        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        UserPrincipal principal = UserPrincipal.fromEmployee(employee);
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
}
