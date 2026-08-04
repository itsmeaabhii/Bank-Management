package com.tcs.bankmanagement.mapper;

import com.tcs.bankmanagement.dto.response.EmployeeResponse;
import com.tcs.bankmanagement.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee employee) {
        if (employee == null) {
            return null;
        }
        return EmployeeResponse.builder()
                .id(employee.getId())
                .username(employee.getUsername())
                .role(employee.getRole())
                .createdAt(employee.getCreatedAt())
                .build();
    }
}
