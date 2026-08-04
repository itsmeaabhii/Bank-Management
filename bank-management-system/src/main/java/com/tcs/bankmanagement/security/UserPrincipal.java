package com.tcs.bankmanagement.security;

import com.tcs.bankmanagement.entity.Customer;
import com.tcs.bankmanagement.entity.Employee;
import com.tcs.bankmanagement.entity.Manager;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Wraps either an Employee or a Customer as a Spring Security principal.
 * The "username" used by Spring Security is the Employee's username, or the
 * Customer's email address.
 */
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String role;

    private UserPrincipal(Long id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public static UserPrincipal fromEmployee(Employee employee) {
        return new UserPrincipal(employee.getId(), employee.getUsername(), employee.getPassword(), employee.getRole());
    }

    public static UserPrincipal fromCustomer(Customer customer) {
        return new UserPrincipal(customer.getId(), customer.getEmail(), customer.getPassword(), customer.getRole());
    }

    public static UserPrincipal fromManager(Manager manager) {
        return new UserPrincipal(manager.getId(), manager.getUsername(), manager.getPassword(), manager.getRole());
    }

    public Long getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
