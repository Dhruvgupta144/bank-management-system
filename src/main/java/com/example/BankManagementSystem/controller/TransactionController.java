package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.dto.*;
import com.example.BankManagementSystem.enums.TransactionStatus;
import com.example.BankManagementSystem.enums.TransactionType;
import com.example.BankManagementSystem.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponseDTO> depositMoney(
            @Valid @RequestBody DepositRequestDTO dto) {

        TransactionResponseDTO savedTransaction =
                transactionService.depositMoney(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedTransaction);
    }

    @PostMapping("/withdrawal")
    public ResponseEntity<TransactionResponseDTO> withdrawalMoney(
            @Valid @RequestBody WithdrawalRequestDTO dto){
        TransactionResponseDTO savedTransaction = transactionService.withdrawalMoney(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedTransaction);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponseDTO> transferMoney(
            @Valid @RequestBody TransferRequestDTO dto){
        TransactionResponseDTO savedTransaction = transactionService.transferMoney(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedTransaction);
    }


    @GetMapping("/{reference}")
    public ResponseEntity<TransactionResponseDTO> getTransactionByReference(
            @PathVariable String reference) {

        TransactionResponseDTO response =
                transactionService.getTransactionByReference(reference);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<TransactionResponseDTO>> getAccountTransactions(
            @PathVariable String accountNumber) {

        List<TransactionResponseDTO> response =
                transactionService.getAccountTransactions(accountNumber);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/account/{accountNumber}/type/{type}")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactionsByType(
            @PathVariable String accountNumber,
            @PathVariable TransactionType type) {

        List<TransactionResponseDTO> response =
                transactionService.getTransactionsByType(accountNumber, type);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/account/{accountNumber}/status/{status}")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactionsByStatus(
            @PathVariable String accountNumber,
            @PathVariable TransactionStatus status) {

        List<TransactionResponseDTO> response =
                transactionService.getTransactionsByStatus(accountNumber, status);

        return ResponseEntity.ok(response);
    }


}