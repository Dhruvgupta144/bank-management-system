
package com.example.BankManagementSystem.dto;

import com.example.BankManagementSystem.entity.Account;
import com.example.BankManagementSystem.entity.Transaction;
import com.example.BankManagementSystem.enums.TransactionStatus;
import com.example.BankManagementSystem.enums.TransactionType;

public class TransactionMapper {

    // Convert DepositRequestDTO into Transaction entity
    public static Transaction toEntity(
            DepositRequestDTO dto,
            Account account,
            String transactionReference) {

        Transaction transaction = new Transaction();

        transaction.setAccount(account);
        transaction.setTransactionReference(transactionReference);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(dto.getAmount());
        transaction.setDescription(dto.getDescription());
        transaction.setStatus(TransactionStatus.SUCCESS);

        return transaction;
    }

    //overloaded function
    public static Transaction toEntity(
            WithdrawalRequestDTO dto,
            Account account,
            String transactionReference) {

        Transaction transaction = new Transaction();

        transaction.setAccount(account);
        transaction.setTransactionReference(transactionReference);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setAmount(dto.getAmount());
        transaction.setDescription(dto.getDescription());
        transaction.setStatus(TransactionStatus.SUCCESS);

        return transaction;
    }
//overloaded function
    public static Transaction toEntity(
            TransferRequestDTO dto,
            Account sender,
            Account receiver,
            String transactionReference) {

        Transaction transaction = new Transaction();

        transaction.setTransactionReference(transactionReference);
        transaction.setAccount(sender);
        transaction.setRelatedAccount(receiver);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(dto.getAmount());
        transaction.setDescription(dto.getDescription());
        transaction.setStatus(TransactionStatus.SUCCESS);

        return transaction;
    }

    // Convert Transaction entity into TransactionResponseDTO
    public static TransactionResponseDTO toResponseDTO(Transaction transaction) {

        TransactionResponseDTO dto = new TransactionResponseDTO();

        dto.setTransactionReference(transaction.getTransactionReference());

        dto.setAccountNumber(
                transaction.getAccount().getAccountNumber()
        );

        dto.setRelatedAccountNumber(
                transaction.getRelatedAccount() != null
                        ? transaction.getRelatedAccount().getAccountNumber()
                        : null
        );

        dto.setTransactionType(transaction.getTransactionType());
        dto.setAmount(transaction.getAmount());
        dto.setDescription(transaction.getDescription());
        dto.setStatus(transaction.getStatus());
        dto.setCreatedAt(transaction.getCreatedAt());

        return dto;
    }


    public static TransactionResponseDTO toHistoryResponseDTO(
            Transaction transaction,
            String accountNumber) {

        TransactionResponseDTO dto = toResponseDTO(transaction);

        if (transaction.getTransactionType() == TransactionType.DEPOSIT) {
            dto.setTransactionDirection("CREDIT");

        } else if (transaction.getTransactionType() == TransactionType.WITHDRAWAL) {
            dto.setTransactionDirection("DEBIT");

        } else if (transaction.getTransactionType() == TransactionType.TRANSFER) {

            if (transaction.getAccount().getAccountNumber()
                    .equals(accountNumber)) {

                dto.setTransactionDirection("DEBIT");

            } else {
                dto.setTransactionDirection("CREDIT");
            }
        }

        return dto;
    }

}
