
package com.example.BankManagementSystem.repository;

import com.example.BankManagementSystem.entity.Transaction;
import com.example.BankManagementSystem.enums.TransactionStatus;
import com.example.BankManagementSystem.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // Find transaction by unique transaction reference
    Optional<Transaction> findByTransactionReference(
            String transactionReference
    );

    // Check whether transaction reference already exists
    boolean existsByTransactionReference(String transactionReference);

    // Find all transactions of an account
    List<Transaction> findByAccount_AccountNumber(
            String accountNumber
    );

    // Find transactions by account number and transaction type
    List<Transaction> findByAccount_AccountNumberAndTransactionType(
            String accountNumber,
            TransactionType transactionType
    );

    // Find transactions by account number and status
    List<Transaction> findByAccount_AccountNumberAndStatus(
            String accountNumber,
            TransactionStatus status
    );

    // Find transactions using related account number
    List<Transaction> findByRelatedAccount_AccountNumber(
            String accountNumber
    );


    @Query("""
    SELECT t FROM Transaction t
    LEFT JOIN FETCH t.account
    LEFT JOIN FETCH t.relatedAccount
    WHERE t.account.accountNumber = :accountNumber
       OR t.relatedAccount.accountNumber = :accountNumber
    ORDER BY t.createdAt DESC
""")
    List<Transaction> findAllTransactionsByAccountNumber(
            @Param("accountNumber") String accountNumber
    );

    @Query("""
    SELECT t FROM Transaction t
    LEFT JOIN FETCH t.account
    LEFT JOIN FETCH t.relatedAccount
    WHERE (t.account.accountNumber = :accountNumber
        OR t.relatedAccount.accountNumber = :accountNumber)
      AND t.transactionType = :transactionType
    ORDER BY t.createdAt DESC
""")
    List<Transaction> findTransactionsByAccountNumberAndType(
            @Param("accountNumber") String accountNumber,
            @Param("transactionType") TransactionType transactionType
    );

    @Query("""
    SELECT t FROM Transaction t
    LEFT JOIN FETCH t.account
    LEFT JOIN FETCH t.relatedAccount
    WHERE (t.account.accountNumber = :accountNumber
        OR t.relatedAccount.accountNumber = :accountNumber)
      AND t.status = :status
    ORDER BY t.createdAt DESC
""")
    List<Transaction> findTransactionsByAccountNumberAndStatus(
            @Param("accountNumber") String accountNumber,
            @Param("status") TransactionStatus status
    );

    @Query(
            value = """
        SELECT t FROM Transaction t
        WHERE t.account.accountNumber = :accountNumber
           OR t.relatedAccount.accountNumber = :accountNumber
        ORDER BY t.createdAt DESC
    """,
            countQuery = """
        SELECT COUNT(t) FROM Transaction t
        WHERE t.account.accountNumber = :accountNumber
           OR t.relatedAccount.accountNumber = :accountNumber
    """
    )
    Page<Transaction> findAllTransactionsByAccountNumber(
            @Param("accountNumber") String accountNumber,
            Pageable pageable
    );


}
