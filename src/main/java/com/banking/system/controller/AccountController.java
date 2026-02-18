package com.banking.system.controller;

import com.banking.system.model.Account;
import com.banking.system.model.Transaction;
import com.banking.system.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class AccountController {

    @Autowired
    private AccountService accountService;

    // -------------------------------------------------------
    // HOME / DASHBOARD
    // -------------------------------------------------------
    @GetMapping("/")
    public String home(Model model) {
        List<Account> accounts = accountService.getAllAccounts();
        model.addAttribute("accounts", accounts);
        model.addAttribute("totalAccounts", accounts.size());
        return "home";
    }

    // -------------------------------------------------------
    // CREATE ACCOUNT
    // -------------------------------------------------------
    @GetMapping("/create-account")
    public String showCreateAccountForm() {
        return "create-account";
    }

    @PostMapping("/create-account")
    public String createAccount(@RequestParam String holderName,
            @RequestParam String email,
            @RequestParam BigDecimal initialDeposit,
            RedirectAttributes redirectAttributes) {
        try {
            Account account = accountService.createAccount(holderName, email, initialDeposit);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully! Your account number is: " + account.getAccountNumber());
            return "redirect:/account-details?accountNumber=" + account.getAccountNumber();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/create-account";
        }
    }

    // -------------------------------------------------------
    // DEPOSIT
    // -------------------------------------------------------
    @GetMapping("/deposit")
    public String showDepositForm() {
        return "deposit";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam String accountNumber,
            @RequestParam BigDecimal amount,
            RedirectAttributes redirectAttributes) {
        try {
            Account account = accountService.deposit(accountNumber, amount);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Deposit of Rs. " + amount + " successful! New balance: Rs. " + account.getBalance());
            return "redirect:/deposit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/deposit";
        }
    }

    // -------------------------------------------------------
    // WITHDRAW
    // -------------------------------------------------------
    @GetMapping("/withdraw")
    public String showWithdrawForm() {
        return "withdraw";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam String accountNumber,
            @RequestParam BigDecimal amount,
            RedirectAttributes redirectAttributes) {
        try {
            Account account = accountService.withdraw(accountNumber, amount);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Withdrawal of Rs. " + amount + " successful! New balance: Rs. " + account.getBalance());
            return "redirect:/withdraw";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/withdraw";
        }
    }

    // -------------------------------------------------------
    // TRANSFER
    // -------------------------------------------------------
    @GetMapping("/transfer")
    public String showTransferForm() {
        return "transfer";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam String fromAccountNumber,
            @RequestParam String toAccountNumber,
            @RequestParam BigDecimal amount,
            RedirectAttributes redirectAttributes) {
        try {
            accountService.transfer(fromAccountNumber, toAccountNumber, amount);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Transfer of Rs. " + amount + " from " + fromAccountNumber + " to " + toAccountNumber
                            + " was successful!");
            return "redirect:/transfer";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/transfer";
        }
    }

    // -------------------------------------------------------
    // ACCOUNT DETAILS
    // -------------------------------------------------------
    @GetMapping("/account-details")
    public String showAccountDetails(@RequestParam(required = false) String accountNumber,
            Model model) {
        if (accountNumber != null && !accountNumber.isBlank()) {
            try {
                Account account = accountService.getAccountByNumber(accountNumber);
                model.addAttribute("account", account);
            } catch (Exception e) {
                model.addAttribute("errorMessage", e.getMessage());
            }
        }
        return "account-details";
    }

    // -------------------------------------------------------
    // TRANSACTION HISTORY
    // -------------------------------------------------------
    @GetMapping("/transactions")
    public String showTransactionHistory(@RequestParam(required = false) String accountNumber,
            Model model) {
        if (accountNumber != null && !accountNumber.isBlank()) {
            try {
                Account account = accountService.getAccountByNumber(accountNumber);
                List<Transaction> transactions = accountService.getTransactionHistory(accountNumber);
                model.addAttribute("account", account);
                model.addAttribute("transactions", transactions);
            } catch (Exception e) {
                model.addAttribute("errorMessage", e.getMessage());
            }
        }
        return "transactions";
    }
}
