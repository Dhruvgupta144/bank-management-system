
package com.example.BankManagementSystem.repository;

import com.example.BankManagementSystem.entity.Account;
import com.example.BankManagementSystem.enums.AccountStatus;
import com.example.BankManagementSystem.enums.AccountType;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;



public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByCustomer_IdAndAccountTypeAndStatus(
            Long customerId,
            AccountType accountType,
            AccountStatus status
    );

    Optional<Account> findByAccountNumberAndStatus(
            String accountNumber,
            AccountStatus status
    );

    List<Account> findByStatus(AccountStatus status);

    List<Account> findByCustomer_CustomerNumber(String customerNumber);

    Optional<Account> findByAccountNumber(String accountNumber);
}
