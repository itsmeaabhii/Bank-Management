package com.tcs.bankmanagement.entity;

import com.tcs.bankmanagement.entity.enums.LoanStatus;
import com.tcs.bankmanagement.entity.enums.LoanType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", nullable = false, length = 20)
    private LoanType loanType;

    @Column(name = "principal_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal principalAmount;

    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

    /** Annual percentage, e.g. 10.50 means 10.5%. Null until a reviewer approves the loan. */
    @Column(name = "interest_rate", precision = 5, scale = 2)
    private BigDecimal interestRate;

    /** Calculated once the interest rate is set at approval time. */
    @Column(name = "emi_amount", precision = 15, scale = 2)
    private BigDecimal emiAmount;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status = LoanStatus.PENDING;

    @Column(length = 500)
    private String purpose;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    /** "ROLE_EMPLOYEE" or "ROLE_MANAGER" — whoever decided this application. */
    @Column(name = "decided_by_role", length = 20)
    private String decidedByRole;

    @Column(name = "decided_by_username")
    private String decidedByUsername;

    @Column(name = "applied_date", nullable = false, updatable = false)
    private LocalDateTime appliedDate;

    @Column(name = "decision_date")
    private LocalDateTime decisionDate;

    @PrePersist
    protected void onCreate() {
        this.appliedDate = LocalDateTime.now();
    }
}
