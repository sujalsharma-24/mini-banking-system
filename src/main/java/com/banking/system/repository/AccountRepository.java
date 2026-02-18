package com.banking.system.repository;

import com.banking.system.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    // Find an account by its unique account number (e.g. "ACC123456789")
    Optional<Account> findByAccountNumber(String accountNumber);

    // Find an account by email address
    Optional<Account> findByEmail(String email);

    // Check if an email is already registered
    boolean existsByEmail(String email);

    // Check if an account number already exists
    boolean existsByAccountNumber(String accountNumber);
}
