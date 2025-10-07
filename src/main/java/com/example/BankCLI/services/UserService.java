package com.example.BankCLI.services;

import java.math.BigDecimal;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.BankCLI.models.UserModel;
import com.example.BankCLI.models.AccountModel;
import com.example.BankCLI.repositories.UserRepository;
import com.example.BankCLI.repositories.AccountRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserModel registerUser(String email, String password, String username) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already registered.");
        }

        // Create user
        UserModel user = new UserModel();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setUsername(username);
        userRepository.save(user); // save first so it has an ID

        // Create account and link user
        AccountModel account = new AccountModel();
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(new BigDecimal("1000.00"));
        account.setAccountType("SAVINGS");
        account.setUser(user);

        //  Link both sides and save account
        user.setAccount(account);
        accountRepository.save(account); // persist account properly

        // Return user (with linked account)
        return userRepository.save(user);
    }

    public UserModel login(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .orElse(null);
    }

    public void viewAccountDetails(UserModel user) {
        System.out.println("\n=== Account Details ===");
        System.out.println("Username: " + user.getUsername());

        if (user.getAccount() != null) {
            System.out.println("Account Number: " + user.getAccount().getAccountNumber());
            System.out.println("Balance: ₦" + user.getAccount().getBalance());
            System.out.println("Account Type: " + user.getAccount().getAccountType());
        } else {
            System.out.println("No linked account found for this user.");
        }
    }

    private String generateAccountNumber() {
        Random rand = new Random();
        return String.format("00%08d", rand.nextInt(100000000));
    }
}
