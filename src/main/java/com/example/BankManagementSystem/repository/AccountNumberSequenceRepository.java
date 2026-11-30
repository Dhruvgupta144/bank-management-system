package com.example.BankManagementSystem.repository;

import com.example.BankManagementSystem.entity.Account;
import com.example.BankManagementSystem.entity.AccountNumberSequence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountNumberSequenceRepository extends JpaRepository<AccountNumberSequence, Long> {
}
