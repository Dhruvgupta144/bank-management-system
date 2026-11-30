
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.AccountMapper;
import com.example.BankManagementSystem.dto.CustomerMapper;
import com.example.BankManagementSystem.entity.Account;
import com.example.BankManagementSystem.entity.AccountNumberSequence;
import com.example.BankManagementSystem.entity.Customer;
import com.example.BankManagementSystem.enums.AccountStatus;
import com.example.BankManagementSystem.enums.CustomerStatus;
import com.example.BankManagementSystem.exception.BusinessRuleException;
import com.example.BankManagementSystem.exception.ResourceNotFoundException;
import com.example.BankManagementSystem.repository.AccountNumberSequenceRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.example.BankManagementSystem.repository.CustomerRepository;
import com.example.BankManagementSystem.repository.AccountRepository;
import com.example.BankManagementSystem.dto.AccountRequestDTO;
import com.example.BankManagementSystem.dto.AccountResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AccountService {
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final AccountNumberSequenceRepository accountNumberSequenceRepository;

    public AccountService(
            CustomerRepository customerRepository,
            AccountRepository accountRepository, AccountNumberSequenceRepository accountNumberSequenceRepository) {

        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.accountNumberSequenceRepository = accountNumberSequenceRepository;
    }

    public AccountResponseDTO openAccount(AccountRequestDTO dto) {

        // Rule 1: Check whether the customer exists
        Customer customer = customerRepository
                .findByCustomerNumber(dto.getCustomerNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found: " + dto.getCustomerNumber()
                        )
                );

        // Rule 2: Only active customers can open accounts
        if (customer.getStatus() != CustomerStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Inactive customers cannot open accounts"
            );
        }

        // Rule 3: Check whether an active account of the same type exists
        boolean accountExists =
                accountRepository.existsByCustomer_IdAndAccountTypeAndStatus(
                        customer.getId(),
                        dto.getAccountType(),
                        AccountStatus.ACTIVE
                );

        if (accountExists) {
            throw new BusinessRuleException(
                    "Customer already has an active account of this type"
            );
        }

        Account account = AccountMapper.toEntity(dto);

        account.setCustomer(customer);
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(BigDecimal.ZERO);
        account.setCurrency("INR");
        account.setStatus(AccountStatus.ACTIVE);

        Account savedAccount = accountRepository.save(account);
        return AccountMapper.toResponseDTO(savedAccount);
    }

    private String generateAccountNumber() {

        AccountNumberSequence sequence =
                accountNumberSequenceRepository.save(
                        new AccountNumberSequence()
                );

        if (sequence.getId() > 999_999_999L) {
            throw new BusinessRuleException(
                    "Account number generation limit reached"
            );
        }

        return "ACC" + String.format("%09d", sequence.getId());
    }

    public AccountResponseDTO getAccountByStatus(
            String accountNumber,
            AccountStatus status) {

        Account account = accountRepository
                .findByAccountNumberAndStatus(accountNumber, status)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found with account number: "
                                        + accountNumber
                        )
                );

        return AccountMapper.toResponseDTO(account);
    }

    public List<AccountResponseDTO> getAllAccountsByStatus(AccountStatus status) {

        List<Account> accounts = accountRepository.findByStatus(status);

        return accounts.stream()
                .map(AccountMapper::toResponseDTO)
                .toList();
    }

    public List<AccountResponseDTO> getCustomerAccounts(String customerNumber) {

        // Step 1: Verify that the customer exists
        Customer customer = customerRepository
                .findByCustomerNumber(customerNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found: " + customerNumber
                        )
                );

        // Step 2: Retrieve all accounts belonging to this customer
        List<Account> accounts =
                accountRepository.findByCustomer_CustomerNumber(
                        customer.getCustomerNumber()
                );

        // Step 3: Convert entities into response DTOs
        return accounts.stream()
                .map(AccountMapper::toResponseDTO)
                .toList();
    }

    public AccountResponseDTO activateAccount(String accountNumber){

        Account account=accountRepository.findByAccountNumberAndStatus(accountNumber,AccountStatus.INACTIVE).orElseThrow(()->new ResourceNotFoundException("Incative account not found:"+accountNumber));

        account.setStatus(AccountStatus.ACTIVE);

        Account updateAccount = accountRepository.save(account);

        return AccountMapper.toResponseDTO(updateAccount);
    }

    public AccountResponseDTO deactivateAccount(String accountNumber){

        Account account=accountRepository.findByAccountNumberAndStatus(accountNumber,AccountStatus.ACTIVE).orElseThrow(()->new ResourceNotFoundException("Incative account not found:"+accountNumber));

        account.setStatus(AccountStatus.INACTIVE);

        Account updateAccount = accountRepository.save(account);

        return AccountMapper.toResponseDTO(updateAccount);
    }

    public AccountResponseDTO closeAccount(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BusinessRuleException(
                    "Account is already closed"
            );
        }

        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessRuleException(
                    "Account cannot be closed while balance is greater than zero"
            );
        }

        account.setStatus(AccountStatus.CLOSED);
        account.setClosedAt(LocalDateTime.now());

        Account updatedAccount = accountRepository.save(account);

        return AccountMapper.toResponseDTO(updatedAccount);
    }

    public AccountResponseDTO getAccount(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        return AccountMapper.toResponseDTO(account);
    }
}
