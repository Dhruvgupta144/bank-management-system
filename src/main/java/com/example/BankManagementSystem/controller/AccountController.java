
package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.enums.AccountStatus;
import org.springframework.web.bind.annotation.*;
import com.example.BankManagementSystem.dto.AccountRequestDTO;
import com.example.BankManagementSystem.dto.AccountResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.example.BankManagementSystem.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponseDTO> openAccount(
            @Valid @RequestBody AccountRequestDTO dto) {

        AccountResponseDTO response = accountService.openAccount(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/active/{accountNumber}")
    public ResponseEntity<AccountResponseDTO> getActiveAccount(
            @PathVariable String accountNumber) {

        AccountResponseDTO response =
                accountService.getAccountByStatus(
                        accountNumber,
                        AccountStatus.ACTIVE
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/closed/{accountNumber}")
    public ResponseEntity<AccountResponseDTO> getClosedAccount(
            @PathVariable String accountNumber) {

        AccountResponseDTO response =
                accountService.getAccountByStatus(
                        accountNumber,
                        AccountStatus.CLOSED
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<List<AccountResponseDTO>> getAllActiveAccount() {

        List<AccountResponseDTO> response =
                accountService.getAllAccountsByStatus(
                        AccountStatus.ACTIVE
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/closed")
    public ResponseEntity<List<AccountResponseDTO>> getAllClosedAccount() {

        List<AccountResponseDTO> response =
                accountService.getAllAccountsByStatus(
                        AccountStatus.CLOSED
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerNumber}")
    public ResponseEntity<List<AccountResponseDTO>> getCustomerAccounts(
            @PathVariable String customerNumber) {

        List<AccountResponseDTO> response =
                accountService.getCustomerAccounts(customerNumber);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{accountNumber}/activate")
    public ResponseEntity<AccountResponseDTO> activateAccount(@PathVariable String  accountNumber){
        AccountResponseDTO response= accountService.activateAccount(accountNumber);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{accountNumber}/deactivate")
    public ResponseEntity<AccountResponseDTO> deactivateAccount(@PathVariable String  accountNumber){
        AccountResponseDTO response= accountService.deactivateAccount(accountNumber);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{accountNumber}/close")
    public ResponseEntity<AccountResponseDTO> closeAccount(@PathVariable String  accountNumber){
        AccountResponseDTO response= accountService.closeAccount(accountNumber);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponseDTO> getAccount(@PathVariable String  accountNumber){
        AccountResponseDTO response= accountService.getAccount(accountNumber);

        return ResponseEntity.ok(response);
    }
}
