package com.banking.system.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", unique = true, nullable = false, length = 12)
    private String accountNumber;

    @NotBlank(message = "Account holder name is required")
    @Column(name = "holder_name", nullable = false)
    private String holderName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Called automatically before saving to database
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.accountNumber = generateAccountNumber();
    }

    // Generates a unique 10-digit account number
    private String generateAccountNumber() {
        long timestamp = System.currentTimeMillis();
        return "ACC" + String.valueOf(timestamp).substring(3, 12);
    }

    // --- Constructors ---
    public Account() {
    }

    public Account(String holderName, String email, BigDecimal balance) {
        this.holderName = holderName;
        this.email = email;
        this.balance = balance;
    }

    // --- Getters and Setters ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
