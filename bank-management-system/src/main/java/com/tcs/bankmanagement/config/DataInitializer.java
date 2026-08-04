package com.tcs.bankmanagement.config;

import com.tcs.bankmanagement.entity.Employee;
import com.tcs.bankmanagement.entity.Manager;
import com.tcs.bankmanagement.repository.EmployeeRepository;
import com.tcs.bankmanagement.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Manager is the top of the role hierarchy with no self-registration endpoint,
 * and employees are provisioned by a Manager rather than self-service. This
 * seeds one default account for each on first startup so the API is testable
 * end-to-end without hand-inserting rows via the H2 console.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private static final String DEFAULT_MANAGER_USERNAME = "manager123";
    private static final String DEFAULT_MANAGER_PASSWORD = "Manager@12345";

    private static final String DEFAULT_EMPLOYEE_USERNAME = "admin1234";
    private static final String DEFAULT_EMPLOYEE_PASSWORD = "Admin@12345";

    private final ManagerRepository managerRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (managerRepository.count() == 0) {
            Manager manager = Manager.builder()
                    .username(DEFAULT_MANAGER_USERNAME)
                    .password(passwordEncoder.encode(DEFAULT_MANAGER_PASSWORD))
                    .build();
            managerRepository.save(manager);
            log.info("Seeded default manager login -> username: {} / password: {}", DEFAULT_MANAGER_USERNAME, DEFAULT_MANAGER_PASSWORD);
        }

        if (employeeRepository.count() == 0) {
            Employee employee = Employee.builder()
                    .username(DEFAULT_EMPLOYEE_USERNAME)
                    .password(passwordEncoder.encode(DEFAULT_EMPLOYEE_PASSWORD))
                    .build();
            employeeRepository.save(employee);
            log.info("Seeded default employee login -> username: {} / password: {}", DEFAULT_EMPLOYEE_USERNAME, DEFAULT_EMPLOYEE_PASSWORD);
        }
    }
}
