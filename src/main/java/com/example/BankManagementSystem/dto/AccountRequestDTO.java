
package com.example.BankManagementSystem.dto;

import com.example.BankManagementSystem.enums.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AccountRequestDTO {

    @NotBlank(message = "Customer number is required")
    @Pattern(
            regexp = "^CUST[0-9]{4,}$",
            message = "Invalid customer number format"
    )
    private String customerNumber;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    // Getters and Setters

    public String getCustomerNumber() {
        return customerNumber;
    }

    public void setCustomerNumber(String customerNumber) {
        this.customerNumber = customerNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
}
