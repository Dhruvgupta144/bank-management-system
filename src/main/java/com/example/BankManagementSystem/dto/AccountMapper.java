package com.example.BankManagementSystem.dto;

import com.example.BankManagementSystem.entity.Account;

public class AccountMapper {

    // Convert Request DTO into Account Entity
    public static Account toEntity(AccountRequestDTO dto) {

        Account account = new Account();

        account.setAccountType(dto.getAccountType());

        return account;
    }

    // Convert Account Entity into Response DTO
    public static AccountResponseDTO toResponseDTO(Account account) {

        AccountResponseDTO dto = new AccountResponseDTO();

        dto.setAccountNumber(account.getAccountNumber());
        dto.setCustomer(
                CustomerMapper.toResponseDTO(account.getCustomer())
        );
        dto.setAccountType(account.getAccountType());
        dto.setBalance(account.getBalance());
        dto.setCurrency(account.getCurrency());
        dto.setStatus(account.getStatus());
        dto.setOpenedAt(account.getOpenedAt());
        dto.setClosedAt(account.getClosedAt());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setUpdatedAt(account.getUpdatedAt());

        return dto;
    }
}
