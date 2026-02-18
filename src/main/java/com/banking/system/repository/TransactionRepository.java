package com.banking.system.repository;

import com.banking.system.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Get all transactions for a specific account, ordered newest first
    List<Transaction> findByAccountIdOrderByTransactionDateDesc(Long accountId);

    // Get all transactions for a specific account number
    List<Transaction> findByAccount_AccountNumberOrderByTransactionDateDesc(String accountNumber);
}
