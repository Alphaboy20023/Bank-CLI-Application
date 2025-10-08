package com.example.BankCLI.models;

import jakarta.persistence.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserModel {
    // define password hash


    // database auto assigns id with this
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    @Email
    private String email;

    // password
    @Column(nullable = false)
    @NotBlank
    @Size(min = 8)
    private String password;

    @NotBlank
    @Size(min = 4)
    private String pin;

    @Column
    private String username;

    public enum Role {
        ADMIN,
        SUPERUSER,
        USER
    }

    // timestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @Column(nullable = false)
    private boolean isActive = true;

    // one user -> one account
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private AccountModel account;

    // make public
    public AccountModel getAccount() {
        return account;
    }

    // Default constructor:
    public UserModel() {
    }

    public UserModel(String email, String password, String username, String pin) {
        this.email = email;
        setPassword(password);
        this.username = username;
        this.pin = pin;
    }

    public void setAccount(AccountModel account) {
        this.account = account;
    }

    // to set createdAt
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters
    // getters are for reading value
    public long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPin() {
        return pin;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters, for updating values
    public void setEmail(String email) {
        this.email = email;
    }

   
    public void setPassword(String password) {
        this.password = password;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

}
