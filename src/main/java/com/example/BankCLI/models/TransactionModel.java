package com.example.BankCLI.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class TransactionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // For transfers, both accounts are used.
    // For deposits, only toAccount is set.
    // For withdrawals, only fromAccount is set.
    @ManyToOne
    @JoinColumn(name = "from_account_id")
    private AccountModel fromAccount;

    @ManyToOne
    @JoinColumn(name = "to_account_id")
    private AccountModel toAccount;

    @Column(nullable = false)
    private String type; // "DEPOSIT", "WITHDRAWAL", "TRANSFER"

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    // constructor
    public TransactionModel() {}

    @ManyToOne
    @JoinColumn(name = "account_id") // foreign key 
    private AccountModel account;

    @PrePersist
    protected void onCreate() {
        this.timestamp = LocalDateTime.now();
    }

    // getters
    public Long getId() { return id; }

    public AccountModel getFromAccount() { return fromAccount; }
    public AccountModel getToAccount() { return toAccount; }

    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }

    // setters
    public void setFromAccount(AccountModel fromAccount) { this.fromAccount = fromAccount; }
    public void setToAccount(AccountModel toAccount) { this.toAccount = toAccount; }
    public void setType(String type) { this.type = type; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
