package com.example.BankCLI.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "accounts")
public class AccountModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    @NotBlank
    private String accountNumber;

    @Column(nullable = false)
    @PositiveOrZero
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false)
    @NotBlank
    private String accountType;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserModel user;

    // get many transactions
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    private List<TransactionModel> transactions;

    // one account -> balance

    // springboot constructor, create empty object and reads when i need it
    public AccountModel() {
    }

    // create accountModel instance, object in memory
    public AccountModel(String accountNumber, String accountType, UserModel user,
            List<TransactionModel> transactions) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.user = user;
        this.transactions = transactions;
    }

    // to set createdAt
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // getters
    public long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getAccountType() {
        return accountType;
    }

    public UserModel getUser() {
        return user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<TransactionModel> getTransactions() {
        return transactions;
    }

    // setters
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setUser(UserModel user) {
        this.user = user;
    }

    public void setTransactions(List<TransactionModel> transactions) {
        this.transactions = transactions;
    }

}
