package com.example.BankCLI.services;

import com.example.BankCLI.models.AccountModel;
import com.example.BankCLI.models.TransactionModel;
import com.example.BankCLI.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    // Log a transaction (Deposit, Withdrawal, or Transfer)
    public TransactionModel recordTransaction(
            AccountModel fromAccount,
            AccountModel toAccount,
            String type,
            BigDecimal amount
    ) {
        TransactionModel transaction = new TransactionModel();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setType(type.toUpperCase()); // e.g. "DEPOSIT", "WITHDRAWAL", "TRANSFER"
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());
        return transactionRepository.save(transaction);
    }

    // Fetch all transactions for a given account
    public java.util.List<TransactionModel> getTransactionsByAccount(AccountModel account) {
        return transactionRepository.findByFromAccountOrToAccount(account, account);
    }

    // Fetch all transactions (admin use)
    public java.util.List<TransactionModel> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
