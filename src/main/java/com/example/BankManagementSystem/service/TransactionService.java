package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.*;
import com.example.BankManagementSystem.repository.AccountRepository;
import com.example.BankManagementSystem.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import com.example.BankManagementSystem.entity.Account;
import com.example.BankManagementSystem.entity.Transaction;

import com.example.BankManagementSystem.enums.AccountStatus;
import com.example.BankManagementSystem.enums.TransactionType;
import com.example.BankManagementSystem.enums.TransactionStatus;

import com.example.BankManagementSystem.exception.ResourceNotFoundException;
import com.example.BankManagementSystem.exception.BusinessRuleException;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository) {

        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }



    @Transactional
    public TransactionResponseDTO depositMoney(DepositRequestDTO dto) {

        // 1. Find account
        Account account = accountRepository
                .findByAccountNumber(dto.getAccountNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + dto.getAccountNumber()
                        )
                );

        // 2. Validate account status
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Deposit is not allowed for inactive or closed accounts"
            );
        }

        // 3. Update balance
        account.setBalance(
                account.getBalance().add(dto.getAmount())
        );

        // 4. Create transaction using mapper
        Transaction transaction = TransactionMapper.toEntity(
                dto,
                account,
                generateTransactionReference()
        );

        // 5. Save transaction
        Transaction savedTransaction =
                transactionRepository.save(transaction);

        // 6. Return response
        return TransactionMapper.toResponseDTO(savedTransaction);
    }

    private String generateTransactionReference() {
        return "TXN" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }

    @Transactional
    public TransactionResponseDTO withdrawalMoney(WithdrawalRequestDTO dto){
        Account account = accountRepository.findByAccountNumber(dto.getAccountNumber())
                .orElseThrow(()-> new ResourceNotFoundException
                        ("Account not found: " + dto.getAccountNumber()));

        if(account.getStatus()!=AccountStatus.ACTIVE){
            throw new BusinessRuleException(
                    " Withdrwal is not allowed for inactive or closed accounts"
            );
        }

        if (account.getBalance().compareTo(dto.getAmount()) < 0) {
            throw new BusinessRuleException(
                    "Insufficient balance"
            );
        }

        account.setBalance(
                account.getBalance().subtract(dto.getAmount())
        );

        Transaction transaction = TransactionMapper.toEntity(
                dto,
                account,
                generateTransactionReference()
        );

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        return TransactionMapper.toResponseDTO(savedTransaction);
    }


    @Transactional
    public TransactionResponseDTO transferMoney(TransferRequestDTO dto) {

        // 1. Check that sender and receiver are different
        if (dto.getSenderAccountNumber()
                .equals(dto.getReceiverAccountNumber())) {

            throw new BusinessRuleException(
                    "Sender and receiver accounts must be different"
            );
        }

        // 2. Find sender account
        Account sender = accountRepository
                .findByAccountNumber(dto.getSenderAccountNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sender account not found: "
                                        + dto.getSenderAccountNumber()
                        )
                );

        // 3. Find receiver account
        Account receiver = accountRepository
                .findByAccountNumber(dto.getReceiverAccountNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Receiver account not found: "
                                        + dto.getReceiverAccountNumber()
                        )
                );

        // 4. Check sender account status
        if (sender.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Sender account is not active"
            );
        }

        // 5. Check receiver account status
        if (receiver.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Receiver account is not active"
            );
        }

        // 6. Check sufficient balance
        if (sender.getBalance().compareTo(dto.getAmount()) < 0) {
            throw new BusinessRuleException(
                    "Insufficient balance in sender account"
            );
        }

        // 7. Deduct amount from sender
        sender.setBalance(
                sender.getBalance().subtract(dto.getAmount())
        );

        // 8. Add amount to receiver
        receiver.setBalance(
                receiver.getBalance().add(dto.getAmount())
        );

        // 9. Create transfer transaction using mapper
        Transaction transaction = TransactionMapper.toEntity(
                dto,
                sender,
                receiver,
                generateTransactionReference()
        );

        // 10. Save transaction
        Transaction savedTransaction =
                transactionRepository.save(transaction);

        // 11. Return response
        return TransactionMapper.toResponseDTO(savedTransaction);
    }


    public TransactionResponseDTO getTransactionByReference(String reference) {

        // 1. Find transaction using its reference number
        Transaction transaction = transactionRepository
                .findByTransactionReference(reference)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transaction not found: " + reference
                        )
                );

        // 2. Convert entity into response DTO
        return TransactionMapper.toResponseDTO(transaction);
    }


    public List<TransactionResponseDTO> getAccountTransactions(
            String accountNumber) {

        // 1. Verify that the account exists
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        // 2. Retrieve all transactions of this account
        List<Transaction> transactions =
                transactionRepository.findAllTransactionsByAccountNumber(accountNumber);

        // 3. Convert transaction entities into response DTOs
        return transactions.stream()
                .map(transaction ->
                        TransactionMapper.toHistoryResponseDTO(
                                transaction,
                                accountNumber
                        )
                )
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getTransactionsByType(
            String accountNumber,
            TransactionType type) {

        // Check whether the account exists
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        // Fetch matching transactions (sender and receiver)
        List<Transaction> transactions =
                transactionRepository.findTransactionsByAccountNumberAndType(
                        accountNumber, type
                );

        // Convert entities into response DTOs
        return transactions.stream()
                .map(TransactionMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getTransactionsByStatus(
            String accountNumber,
            TransactionStatus status) {

        // Verify that the account exists
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        // Fetch transactions for both sender and receiver
        List<Transaction> transactions =
                transactionRepository.findTransactionsByAccountNumberAndStatus(
                        accountNumber, status
                );

        // Convert entities into response DTOs
        return transactions.stream()
                .map(TransactionMapper::toResponseDTO)
                .toList();
    }
}
