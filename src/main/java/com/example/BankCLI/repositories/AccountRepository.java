package com.example.BankCLI.repositories;

import com.example.BankCLI.models.AccountModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<AccountModel, Long> {
    Optional<AccountModel> findByAccountNumber(String accountNumber);
    // Optional<AccountModel> findById(String accountId);
    
}
