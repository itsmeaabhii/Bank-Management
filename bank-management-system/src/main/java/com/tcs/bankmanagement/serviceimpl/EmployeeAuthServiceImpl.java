package com.tcs.bankmanagement.serviceimpl;

import com.tcs.bankmanagement.dto.request.EmployeeLoginRequest;
import com.tcs.bankmanagement.dto.response.LoginResponse;
import com.tcs.bankmanagement.security.JwtTokenProvider;
import com.tcs.bankmanagement.security.UserPrincipal;
import com.tcs.bankmanagement.service.EmployeeAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeAuthServiceImpl implements EmployeeAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public LoginResponse login(EmployeeLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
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
}
