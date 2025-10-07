package com.example.BankCLI.services;

import com.example.BankCLI.models.AccountModel;
import com.example.BankCLI.models.UserModel;
import com.example.BankCLI.repositories.UserRepository;
import com.example.BankCLI.repositories.AccountRepository;
import com.example.BankCLI.services.TransactionService;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionService transactionService;

    // create a new account for user
    public AccountModel createAccount(Long userId) {
        Optional<UserModel> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found with id " + userId);
        }

        UserModel user = userOptional.get();

        // prevent duplicate account
        if (user.getAccount() != null) {
            throw new RuntimeException("User already has an account");
        }

        // create account
        AccountModel account = new AccountModel();
        account.setUser(user);
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(BigDecimal.ZERO);

        AccountModel savedAccount = accountRepository.save(account);

        // link to user
        user.setAccount(savedAccount);
        userRepository.save(user);

        return savedAccount;
    }

    // Deposit to account
    public AccountModel deposit(String accountNumber, BigDecimal amount) {
        AccountModel account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        return accountRepository.save(account);
    }

    // withdraw from an account
    public AccountModel withdraw(String accountNumber, BigDecimal amount) {
        AccountModel account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        return accountRepository.save(account);
    }


    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new RuntimeException("Cannot transfer to the same account");
        }

        AccountModel fromAccount = accountRepository.findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new RuntimeException("Sender account not found"));

        AccountModel toAccount = accountRepository.findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance in sender account");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        transactionService.recordTransaction(fromAccount, toAccount, "TRANSFER", amount);
    }

    public AccountModel getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    // get account balance
    public BigDecimal getBalance(String accountNumber) {
        AccountModel account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return account.getBalance();
    }

    // auto generates account
    private String generateAccountNumber() {
        return String.valueOf(Math.abs(UUID.randomUUID().getMostSignificantBits())).substring(0, 10);
    }
}
