package com.tcs.bankmanagement.serviceimpl;

import com.tcs.bankmanagement.dto.request.EmployeeCreateRequest;
import com.tcs.bankmanagement.dto.request.EmployeeUpdateRequest;
import com.tcs.bankmanagement.dto.response.EmployeeResponse;
import com.tcs.bankmanagement.entity.Employee;
import com.tcs.bankmanagement.exception.DuplicateResourceException;
import com.tcs.bankmanagement.exception.ResourceNotFoundException;
import com.tcs.bankmanagement.mapper.EmployeeMapper;
import com.tcs.bankmanagement.repository.EmployeeRepository;
import com.tcs.bankmanagement.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;

    @Override
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        if (employeeRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("An employee with username '" + request.getUsername() + "' already exists");
        }

        Employee employee = Employee.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        return employeeMapper.toResponse(findEmployeeOrThrow(id));
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee employee = findEmployeeOrThrow(id);

        if (request.getUsername() != null && !request.getUsername().equals(employee.getUsername())) {
            if (employeeRepository.existsByUsername(request.getUsername())) {
                throw new DuplicateResourceException("An employee with username '" + request.getUsername() + "' already exists");
            }
            employee.setUsername(request.getUsername());
        }
        if (request.getPassword() != null) {
            employee.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponse(saved);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        employeeRepository.delete(employee);
    }

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }
}
