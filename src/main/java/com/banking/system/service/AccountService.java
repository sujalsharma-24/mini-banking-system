package com.banking.system.service;

import com.banking.system.model.Account;
import com.banking.system.model.Transaction;
import com.banking.system.repository.AccountRepository;
import com.banking.system.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // -------------------------------------------------------
    // CREATE ACCOUNT
    // -------------------------------------------------------
    public Account createAccount(String holderName, String email, BigDecimal initialDeposit) {
        // Check if email is already registered
        if (accountRepository.existsByEmail(email)) {
            throw new RuntimeException("An account with this email already exists.");
        }

        // Validate initial deposit
        if (initialDeposit == null || initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Initial deposit cannot be negative.");
        }

        // Create and save the account
        Account account = new Account(holderName, email, initialDeposit);
        account = accountRepository.save(account);

        // Record the initial deposit as a transaction (if > 0)
        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
            Transaction tx = new Transaction(
                    account,
                    "DEPOSIT",
                    initialDeposit,
                    initialDeposit,
                    null,
                    "Initial deposit on account creation");
            transactionRepository.save(tx);
        }

        return account;
    }

    // -------------------------------------------------------
    // DEPOSIT MONEY
    // -------------------------------------------------------
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Deposit amount must be greater than zero.");
        }

        Account account = findByAccountNumberOrThrow(accountNumber);
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        account = accountRepository.save(account);

        // Record the transaction
        Transaction tx = new Transaction(account, "DEPOSIT", amount, newBalance, null, "Deposit");
        transactionRepository.save(tx);

        return account;
    }

    // -------------------------------------------------------
    // WITHDRAW MONEY
    // -------------------------------------------------------
    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Withdrawal amount must be greater than zero.");
        }

        Account account = findByAccountNumberOrThrow(accountNumber);

        // Balance check — cannot withdraw more than available balance
        if (amount.compareTo(account.getBalance()) > 0) {
            throw new RuntimeException("Insufficient balance. Available: " + account.getBalance());
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        account = accountRepository.save(account);

        // Record the transaction
        Transaction tx = new Transaction(account, "WITHDRAWAL", amount, newBalance, null, "Withdrawal");
        transactionRepository.save(tx);

        return account;
    }

    // -------------------------------------------------------
    // TRANSFER MONEY
    // -------------------------------------------------------
    @Transactional
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero.");
        }

        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new RuntimeException("Cannot transfer to the same account.");
        }

        Account fromAccount = findByAccountNumberOrThrow(fromAccountNumber);
        Account toAccount = findByAccountNumberOrThrow(toAccountNumber);

        // Balance check
        if (amount.compareTo(fromAccount.getBalance()) > 0) {
            throw new RuntimeException("Insufficient balance. Available: " + fromAccount.getBalance());
        }

        // Deduct from sender
        BigDecimal fromNewBalance = fromAccount.getBalance().subtract(amount);
        fromAccount.setBalance(fromNewBalance);
        accountRepository.save(fromAccount);

        // Add to receiver
        BigDecimal toNewBalance = toAccount.getBalance().add(amount);
        toAccount.setBalance(toNewBalance);
        accountRepository.save(toAccount);

        // Record TRANSFER_OUT for sender
        Transaction txOut = new Transaction(
                fromAccount, "TRANSFER_OUT", amount, fromNewBalance,
                toAccountNumber, "Transfer to " + toAccount.getHolderName());
        transactionRepository.save(txOut);

        // Record TRANSFER_IN for receiver
        Transaction txIn = new Transaction(
                toAccount, "TRANSFER_IN", amount, toNewBalance,
                fromAccountNumber, "Transfer from " + fromAccount.getHolderName());
        transactionRepository.save(txIn);
    }

    // -------------------------------------------------------
    // GET ACCOUNT DETAILS
    // -------------------------------------------------------
    public Account getAccountByNumber(String accountNumber) {
        return findByAccountNumberOrThrow(accountNumber);
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // -------------------------------------------------------
    // GET TRANSACTION HISTORY
    // -------------------------------------------------------
    public List<Transaction> getTransactionHistory(String accountNumber) {
        // Verify account exists first
        findByAccountNumberOrThrow(accountNumber);
        return transactionRepository.findByAccount_AccountNumberOrderByTransactionDateDesc(accountNumber);
    }

    // -------------------------------------------------------
    // HELPER METHOD
    // -------------------------------------------------------
    private Account findByAccountNumberOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with number: " + accountNumber));
    }
}
