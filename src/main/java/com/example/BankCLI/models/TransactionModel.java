package com.example.BankCLI.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "transactions")
public class TransactionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    @NotBlank
    private String transactionType; // deposit withdrawal or transfers

    @Column(nullable = false)
    @NotBlank
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;



    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private AccountModel account;

    public TransactionModel() {
    }

    // model constructor
    public TransactionModel(String transactionType, BigDecimal amount, AccountModel account) {
        this.transactionType = transactionType;
        this.amount = amount;
        this.account = account;
    }

    @PrePersist
    protected void onCreate()
    { this.createdAt = LocalDateTime.now(); }

    // getters
    public Long getId() {
        return id;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }
    public LocalDateTime getCreatedAt() { return createdAt; }


    // setters
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
